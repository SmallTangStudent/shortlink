package com.nageoffer.shortlink.admin.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nageoffer.shortlink.admin.common.constant.RedisCacheConstant;
import com.nageoffer.shortlink.admin.common.convention.exception.ClientException;
import com.nageoffer.shortlink.admin.common.enums.UserErrorCodeEnum;
import com.nageoffer.shortlink.admin.dao.entity.UserDo;
import com.nageoffer.shortlink.admin.dao.mapper.UserMapper;
import com.nageoffer.shortlink.admin.dto.req.UserLoginReqDTO;
import com.nageoffer.shortlink.admin.dto.req.UserReqDTO;
import com.nageoffer.shortlink.admin.dto.req.UserUpdateReqDTO;
import com.nageoffer.shortlink.admin.dto.resp.UserLoginRespDTO;
import com.nageoffer.shortlink.admin.dto.resp.UserRespDTO;
import com.nageoffer.shortlink.admin.service.GroupService;
import com.nageoffer.shortlink.admin.service.UserService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.nageoffer.shortlink.admin.common.constant.RedisCacheConstant.USER_LOGIN_KEY;

/**
 * @Date 2025/12/3 20:16
 * @Author 唐晓聪
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDo> implements UserService {

    private final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;
    private final RedissonClient redissonClient;
    private final StringRedisTemplate stringRedisTemplate;
    private final GroupService  groupService;

    //使用redision中的分布式锁来防止大量用户同时注入相同的用户名(上锁就只能一个人注入数据库，其他人只能返回失败)
    @Override
    public UserRespDTO getUserByUsername(String username) {
        //直接编写的sql
        LambdaQueryWrapper<UserDo> wrapper = Wrappers.lambdaQuery(UserDo.class).eq(UserDo::getUsername, username);
        UserDo userDo = baseMapper.selectOne(wrapper);
        if (userDo == null) {
            throw new ClientException(UserErrorCodeEnum.USER_NULL);
        }
        UserRespDTO result = new UserRespDTO();
        BeanUtils.copyProperties(userDo, result); // 此方法需要判空才可以，否则会报错
        return result;
    }

    @Override
    public Boolean hasUserName(String username) {
//        LambdaQueryWrapper<UserDo> eq = Wrappers.lambdaQuery(UserDo.class).eq(UserDo::getUsername, username);
//        UserDo userDo = baseMapper.selectOne(eq);
//        return userDo == null;//为空则不存在 返回为真
        return !userRegisterCachePenetrationBloomFilter.contains(username);//布隆过滤器,只有在注册功能才可以使用,进行注入布隆过滤器中
    }

    @Override
    public void register(UserReqDTO userReqDTO) {
        if (!hasUserName(userReqDTO.getUsername())) {
//            System.out.println("抛异常了");
            throw new ClientException(UserErrorCodeEnum.USER_NAME_EXIST);
        }
        RLock lock = redissonClient.getLock(RedisCacheConstant.LOCK_USER_REGISTER_KEY + userReqDTO.getUsername());
        try {//使用try是为了释放锁
            if (lock.tryLock()) {//开锁
                /**
                 * trylock：
                 * 立即尝试获取锁，如果锁当前是空闲的 → 获取成功，返回true；
                 * 如果锁已被其他线程占用 → 不会阻塞等待，直接返回false。
                 */
                try {
                    int save = baseMapper.insert(BeanUtil.toBean(userReqDTO, UserDo.class));
                    if (save <= 0) {
                        throw new ClientException(UserErrorCodeEnum.USER_SAVE_ERROR);
                    }
                }catch (DuplicateKeyException ex){
                    throw new ClientException(UserErrorCodeEnum.USER_EXIST);
                }

                //注册成功加入布隆过滤器
                userRegisterCachePenetrationBloomFilter.add(userReqDTO.getUsername());
                groupService.saveGroup(userReqDTO.getUsername(),"默认分组");
                return;
            }
            throw new ClientException(UserErrorCodeEnum.USER_NAME_EXIST);

        } finally {
            lock.unlock();

        }

    }

    @Override
    public void update(UserUpdateReqDTO userUpdateReqDTO) {
        //TODO 没有实现确认为在线用户
        LambdaUpdateWrapper<UserDo> updateWrapper = Wrappers.lambdaUpdate(UserDo.class).eq(UserDo::getUsername, userUpdateReqDTO.getUsername());
        int update = baseMapper.update(BeanUtil.toBean(userUpdateReqDTO, UserDo.class), updateWrapper);
        if (update <= 0) {
            throw new ClientException(UserErrorCodeEnum.USER_UPDATE_ERROR);
        }
    }

    /**
     * 用户登录
     *
     * @param userLoginReqDTO
     * @return
     */
    public UserLoginRespDTO login(UserLoginReqDTO userLoginReqDTO) {
        //登录功能其实就是查询操作
        LambdaQueryWrapper<UserDo> wrapper = Wrappers.lambdaQuery(UserDo.class)
                .eq(UserDo::getUsername, userLoginReqDTO.getUsername())
                .eq(UserDo::getPassword, userLoginReqDTO.getPassword())
                .eq(UserDo::getDelFlag, "0");
        UserDo userDo = baseMapper.selectOne(wrapper);
        if (userDo == null) {
            throw new ClientException(UserErrorCodeEnum.USER_NULL);
        }
        Map<Object, Object> hasLoginMap = stringRedisTemplate.opsForHash().entries("login_" + userLoginReqDTO.getUsername());
        if (CollUtil.isNotEmpty(hasLoginMap)) {
            String token = hasLoginMap.keySet().stream().findFirst().map(Object::toString).orElseThrow(() -> new ClientException("登陆失败"));
            return new UserLoginRespDTO(token);//支持重复登录--多端登录---使用的是相同的token
        }
        String uuid = UUID.randomUUID().toString();
        //JSON.toJSONString(uuid)是用户信息
        //   stringRedisTemplate.opsForValue().set(uuid, JSON.toJSONString(uuid), 30, TimeUnit.MINUTES);
        /**
         * 有BUG就是可以重复登录的----解决
         * rdis中的hash结构
         * Hash
         * Key:login_用户名
         * Value:
         * Key:token(标识)
         * Value:JSON字符串(用户信息)
         */
//下边无法设置有效时间
        stringRedisTemplate.opsForHash().put(USER_LOGIN_KEY + userLoginReqDTO.getUsername(), uuid, JSON.toJSONString(userLoginReqDTO));
//需要特定的函数设置有效时间
        stringRedisTemplate.expire(USER_LOGIN_KEY + userLoginReqDTO.getUsername(), 30, TimeUnit.MINUTES);
        return new UserLoginRespDTO(uuid);//返回token
    }

    /**
     * 判断是否已登陆
     *
     * @param token
     * @return
     */

    @Override
    public Boolean checklogin(String name, String token) {
        //检查是否登录---检查redis是否还存储啊token(key)
        return stringRedisTemplate.opsForHash().get(USER_LOGIN_KEY + name, token) != null;
    }

    @Override
    public void loginout(String username, String token) {
        //退出登录----删除redis中的数据就可以
        Object o = stringRedisTemplate.opsForHash().get(USER_LOGIN_KEY + username, token);
        if (o == null) {
            throw new ClientException(UserErrorCodeEnum.USER_NOT_LOGIN);
        }
        stringRedisTemplate.opsForHash().delete(USER_LOGIN_KEY + username, token);
    }
}
