package com.nageoffer.shortlink.admine.service.impl;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nageoffer.shortlink.admine.common.convention.exception.ClientException;
import com.nageoffer.shortlink.admine.common.enums.UserErrorCodeEnum;
import com.nageoffer.shortlink.admine.dao.entity.UserDo;
import com.nageoffer.shortlink.admine.dao.mapper.UserMapper;
import com.nageoffer.shortlink.admine.dto.req.UserReqDTO;
import com.nageoffer.shortlink.admine.dto.resp.UserRespDTO;
import com.nageoffer.shortlink.admine.service.UserService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBloomFilter;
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
        int save = baseMapper.insert(BeanUtil.toBean(userReqDTO, UserDo.class));
        if (save <= 0) {
            throw new ClientException(UserErrorCodeEnum.USER_SAVE_ERROR);
        }
        //注册成功加入布隆过滤器
        userRegisterCachePenetrationBloomFilter.add(userReqDTO.getUsername());
    }
}
