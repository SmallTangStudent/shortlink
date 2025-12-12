package com.nageoffer.shortlink.project.config;


import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * @Date 2025/12/4 23:26
 * @Author 唐晓聪
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createTime", Date.class, DateTime.now());
        this.strictUpdateFill(metaObject, "updateTime", Date.class, DateTime.now());
        this.strictUpdateFill(metaObject, "delFlag", ()->0,Integer.class);

    }

    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", Date.class, DateTime.now());
        this.strictUpdateFill(metaObject, "delFlag", ()->0,Integer.class);
    }
}
