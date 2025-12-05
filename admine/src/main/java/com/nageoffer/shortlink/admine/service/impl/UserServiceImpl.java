package com.nageoffer.shortlink.admine.service.impl;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nageoffer.shortlink.admine.common.constant.RedisCacheConstant;
import com.nageoffer.shortlink.admine.common.convention.exception.ClientException;
import com.nageoffer.shortlink.admine.common.enums.UserErrorCodeEnum;
import com.nageoffer.shortlink.admine.dao.entity.UserDo;
import com.nageoffer.shortlink.admine.dao.mapper.UserMapper;
import com.nageoffer.shortlink.admine.dto.req.UserReqDTO;
import com.nageoffer.shortlink.admine.dto.req.UserUpdateReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.UserRespDTO;
import com.nageoffer.shortlink.admine.service.UserService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * @Date 2025/12/3 20:16
 * @Author 唐晓聪
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDo> implements UserService {

    private  final RBloomFilter<String> userRegisterCachePenetrationBloomFilter;
    private final RedissonClient redissonClient;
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
        BeanUtils.copyProperties(userDo,result); // 此方法需要判空才可以，否则会报错
        return result;
    }

    @Override
    public Boolean hasUserName(String username) {
//        LambdaQueryWrapper<UserDo> eq = Wrappers.lambdaQuery(UserDo.class).eq(UserDo::getUsername, username);
//        UserDo userDo = baseMapper.selectOne(eq);
//        return userDo == null;//为空则不存在 返回为真
    return ! userRegisterCachePenetrationBloomFilter.contains(username);//布隆过滤器,只有在注册功能才可以使用,进行注入布隆过滤器中
    }

    @Override
    public void register(UserReqDTO userReqDTO) {
        if (!hasUserName(userReqDTO.getUsername())) {
//            System.out.println("抛异常了");
            throw  new ClientException(UserErrorCodeEnum.USER_NAME_EXIST);
        }
        RLock lock = redissonClient.getLock(RedisCacheConstant.LOCK_USER_REGISTER_KEY + userReqDTO.getUsername());
        try {//使用try是为了释放锁
            if (lock.tryLock()){//开锁
                /**
                 * trylock：
                 * 立即尝试获取锁，如果锁当前是空闲的 → 获取成功，返回true；
                 * 如果锁已被其他线程占用 → 不会阻塞等待，直接返回false。
                 */
                int save = baseMapper.insert(BeanUtil.toBean(userReqDTO, UserDo.class));
                if (save <= 0) {
                    throw new ClientException(UserErrorCodeEnum.USER_SAVE_ERROR);
                }
                //注册成功加入布隆过滤器
                userRegisterCachePenetrationBloomFilter.add(userReqDTO.getUsername());
                return;
            }
            throw new ClientException(UserErrorCodeEnum.USER_NAME_EXIST);
        }
        finally {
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
}
