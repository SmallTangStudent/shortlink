package com.nageoffer.shortlink.admine.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.nageoffer.shortlink.admine.common.convention.exception.ClientException;
import com.nageoffer.shortlink.admine.common.enums.UserErrorCodeEnum;
import com.nageoffer.shortlink.admine.dao.entity.UserDo;
import com.nageoffer.shortlink.admine.dao.mapper.UserMapper;
import com.nageoffer.shortlink.admine.dto.resp.UserRespDTO;
import com.nageoffer.shortlink.admine.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * @Date 2025/12/3 20:16
 * @Author 唐晓聪
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, UserDo> implements UserService {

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
}
