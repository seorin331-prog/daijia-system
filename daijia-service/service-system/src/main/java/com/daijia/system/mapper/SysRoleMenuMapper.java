package com.daijia.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.daijia.system.entity.SysRoleMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysRoleMenuMapper extends BaseMapper<SysRoleMenu> {

    @Select("<script>SELECT menu_id FROM sys_role_menu WHERE role_id IN " +
            "<foreach item='id' collection='roleIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach></script>")
    List<Long> getMenuIdsByRoleIds(List<Long> roleIds);
}
