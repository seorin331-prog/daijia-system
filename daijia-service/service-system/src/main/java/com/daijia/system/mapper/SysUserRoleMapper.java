package com.daijia.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daijia.system.entity.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 批量插入用户角色
     */
    default void insertBatch(List<SysUserRole> list) {
        list.forEach(this::insert);
    }
}
