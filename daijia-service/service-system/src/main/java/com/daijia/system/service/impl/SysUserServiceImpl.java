package com.daijia.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.daijia.common.exception.BusinessException;
import com.daijia.system.dto.*;
import com.daijia.system.entity.SysMenu;
import com.daijia.system.entity.SysRole;
import com.daijia.system.entity.SysUser;
import com.daijia.system.entity.SysUserRole;
import com.daijia.system.mapper.*;
import com.daijia.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统用户服务实现 (RBAC)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser>
        implements SysUserService {

    private final SysRoleMapper     roleMapper;
    private final SysMenuMapper     menuMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRoleMenuMapper roleMenuMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 管理员登录
     */
    @Override
    public SysUserDTO login(String username, String password) {
        SysUser user = this.getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getIsDeleted, 0));

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        this.updateById(user);

        return toDTO(user);
    }

    /**
     * 分页查询用户列表
     */
    @Override
    public IPage<SysUserDTO> pageUsers(SysUserQueryDTO query) {
        Page<SysUser> page = new Page<>(query.getPage(), query.getSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getIsDeleted, 0)
                .like(query.getUsername() != null, SysUser::getUsername, query.getUsername())
                .like(query.getRealName() != null, SysUser::getRealName, query.getRealName())
                .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus())
                .orderByDesc(SysUser::getCreateTime);

        IPage<SysUser> userPage = this.page(page, wrapper);
        return userPage.convert(this::toDTO);
    }

    /**
     * 创建用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(CreateUserDTO dto) {
        // 检查用户名唯一性
        long count = this.count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        this.save(user);

        // 分配角色
        if (!CollectionUtils.isEmpty(dto.getRoleIds())) {
            assignRoles(user.getId(), dto.getRoleIds());
        }
    }

    /**
     * 获取用户权限（菜单+按钮）
     */
    @Override
    public UserPermissionDTO getUserPermissions(Long userId) {
        // 查询用户角色
        List<SysUserRole> userRoles = userRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));

        if (CollectionUtils.isEmpty(userRoles)) {
            return new UserPermissionDTO();
        }

        List<Long> roleIds = userRoles.stream()
                .map(SysUserRole::getRoleId).collect(Collectors.toList());

        // 查询角色对应的菜单权限
        List<Long> menuIds = roleMenuMapper.getMenuIdsByRoleIds(roleIds);
        if (CollectionUtils.isEmpty(menuIds)) {
            return new UserPermissionDTO();
        }

        List<SysMenu> menus = menuMapper.selectBatchIds(menuIds);

        // 构建权限树
        UserPermissionDTO permDto = new UserPermissionDTO();
        permDto.setMenus(buildMenuTree(menus.stream()
                .filter(m -> m.getMenuType() != 3)  // 排除按钮
                .collect(Collectors.toList()), 0L));
        permDto.setPermissions(menus.stream()
                .filter(m -> m.getMenuType() == 3 && m.getPermission() != null)
                .map(SysMenu::getPermission)
                .collect(Collectors.toList()));

        return permDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        // 删除旧角色
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, userId));

        // 新增角色
        if (!CollectionUtils.isEmpty(roleIds)) {
            List<SysUserRole> userRoles = roleIds.stream().map(roleId -> {
                SysUserRole ur = new SysUserRole();
                ur.setUserId(userId);
                ur.setRoleId(roleId);
                return ur;
            }).collect(Collectors.toList());
            userRoleMapper.insertBatch(userRoles);
        }
    }

    /**
     * 导出用户数据（Excel）
     */
    @Override
    public byte[] exportUsers(SysUserQueryDTO query) {
        List<SysUser> users = this.list(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getIsDeleted, 0)
                .orderByDesc(SysUser::getCreateTime));

        // 使用Apache POI生成Excel
        try (org.apache.poi.xssf.usermodel.XSSFWorkbook workbook =
                     new org.apache.poi.xssf.usermodel.XSSFWorkbook()) {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("用户列表");

            // 表头
            org.apache.poi.ss.usermodel.Row header = sheet.createRow(0);
            String[] headers = {"ID", "用户名", "真实姓名", "邮箱", "手机号", "状态", "创建时间"};
            for (int i = 0; i < headers.length; i++) {
                header.createCell(i).setCellValue(headers[i]);
            }

            // 数据行
            for (int i = 0; i < users.size(); i++) {
                SysUser u = users.get(i);
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(u.getId());
                row.createCell(1).setCellValue(u.getUsername());
                row.createCell(2).setCellValue(u.getRealName() != null ? u.getRealName() : "");
                row.createCell(3).setCellValue(u.getEmail() != null ? u.getEmail() : "");
                row.createCell(4).setCellValue(u.getPhone() != null ? u.getPhone() : "");
                row.createCell(5).setCellValue(u.getStatus() == 1 ? "启用" : "禁用");
                row.createCell(6).setCellValue(u.getCreateTime() != null
                        ? u.getCreateTime().toString() : "");
            }

            java.io.ByteArrayOutputStream os = new java.io.ByteArrayOutputStream();
            workbook.write(os);
            return os.toByteArray();
        } catch (Exception e) {
            throw new BusinessException("导出Excel失败: " + e.getMessage());
        }
    }

    @Override
    public SysUserDTO getUserById(Long userId) {
        SysUser user = this.getById(userId);
        if (user == null) throw new BusinessException("用户不存在");
        return toDTO(user);
    }

    // ===== 私有方法 =====

    private List<SysMenuDTO> buildMenuTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> parentId.equals(m.getParentId()))
                .map(m -> {
                    SysMenuDTO dto = new SysMenuDTO();
                    dto.setId(m.getId());
                    dto.setMenuName(m.getMenuName());
                    dto.setPath(m.getPath());
                    dto.setComponent(m.getComponent());
                    dto.setIcon(m.getIcon());
                    dto.setSortOrder(m.getSortOrder());
                    dto.setChildren(buildMenuTree(menus, m.getId()));
                    return dto;
                })
                .sorted(java.util.Comparator.comparingInt(SysMenuDTO::getSortOrder))
                .collect(Collectors.toList());
    }

    private SysUserDTO toDTO(SysUser user) {
        SysUserDTO dto = new SysUserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setRealName(user.getRealName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setAvatar(user.getAvatar());
        dto.setStatus(user.getStatus());
        dto.setLastLoginTime(user.getLastLoginTime());
        dto.setCreateTime(user.getCreateTime());
        return dto;
    }
}
