package io.hehe.modules.sys.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.exception.HeheException;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.sec.password.PasswordUtils;
import io.hehe.modules.sec.user.SecurityUser;
import io.hehe.modules.sec.user.UserDetail;
import io.hehe.modules.sys.dto.SysUserDTO;
import io.hehe.modules.sys.entity.SysUserEntity;
import io.hehe.modules.sys.enums.SuperAdminEnum;
import io.hehe.modules.sys.mapper.SysUserMapper;
import io.hehe.modules.sys.query.SysUserQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 系统用户服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysUserService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date", "username", "gender", "dept_id");

    /**
     * 用户数据访问对象。
     */
    private final SysUserMapper sysUserMapper;
    /**
     * 角色用户关系服务。
     */
    private final SysRoleUserService sysRoleUserService;
    /**
     * 部门服务。
     */
    private final SysDeptService sysDeptService;

    /**
     * 分页查询用户。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysUserDTO> page(SysUserQuery query) {
        applyDataScope(query);
        Page<SysUserEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        List<SysUserEntity> list = sysUserMapper.selectPageList(page, query);

        page.setRecords(list);
        return ConvertUtils.sourceToTarget(page, SysUserDTO.class);
    }

    /**
     * 查询用户列表。
     *
     * @param query 查询条件
     * @return 用户列表
     */
    public List<SysUserDTO> list(SysUserQuery query) {
        applyDataScope(query);
        List<SysUserEntity> entityList = sysUserMapper.selectQueryList(query);

        return ConvertUtils.sourceToTarget(entityList, SysUserDTO.class);
    }

    /**
     * 根据ID查询用户。
     *
     * @param id 用户ID
     * @return 用户信息
     */
    public SysUserDTO get(Long id) {
        SysUserEntity entity = sysUserMapper.getById(id);
        return ConvertUtils.sourceToTarget(entity, SysUserDTO.class);
    }

    /**
     * 根据用户名查询用户。
     *
     * @param username 用户名
     * @return 用户信息
     */
    public SysUserDTO getByUsername(String username) {
        SysUserEntity entity = sysUserMapper.getByUsername(username);
        return ConvertUtils.sourceToTarget(entity, SysUserDTO.class);
    }

    /**
     * 保存用户。
     *
     * @param dto 用户传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysUserDTO dto) {
        SysUserEntity entity = ConvertUtils.sourceToTarget(dto, SysUserEntity.class);
        String password = PasswordUtils.encode(entity.getPassword());
        entity.setPassword(password);
        entity.setSuperAdmin(SuperAdminEnum.NO.value());
        sysUserMapper.insert(entity);
        sysRoleUserService.saveOrUpdate(entity.getId(), dto.getRoleIdList());
    }

    /**
     * 更新用户。
     * <p>注意：superAdmin 字段不参与接口更新（置 null 后 updateById 会忽略该字段），
     * 超管标志变更只能通过数据库层面操作，防止持有本接口权限的普通管理员提权。</p>
     *
     * @param dto 用户传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysUserDTO dto) {
        SysUserEntity entity = ConvertUtils.sourceToTarget(dto, SysUserEntity.class);
        entity.setSuperAdmin(null);
        if (StrUtil.isBlank(dto.getPassword())) {
            entity.setPassword(null);
        } else {
            String password = PasswordUtils.encode(entity.getPassword());
            entity.setPassword(password);
        }
        sysUserMapper.updateById(entity);
        sysRoleUserService.saveOrUpdate(entity.getId(), dto.getRoleIdList());
    }

    /**
     * 批量删除用户。
     *
     * @param ids 用户ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long[] ids) {
        Long currentUserId = SecurityUser.getUserId();
        for (Long id : ids) {
            SysUserEntity user = sysUserMapper.selectById(id);
            if (user == null) {
                continue;
            }
            //超级管理员不允许删除
            if (user.getSuperAdmin() == SuperAdminEnum.YES.value()) {
                throw new HeheException(ErrorCode.SUPER_ADMIN);
            }
            //当前登录用户不允许删除
            if (id.equals(currentUserId)) {
                throw new HeheException(ErrorCode.DELETE_SELF_ERROR);
            }
        }

        sysUserMapper.deleteByIds(Arrays.asList(ids));
        sysRoleUserService.deleteByUserIds(ids);
    }

    /**
     * 修改密码。
     *
     * @param id 用户ID
     * @param newPassword 新密码
     */
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(Long id, String newPassword) {
        sysUserMapper.updatePassword(id, PasswordUtils.encode(newPassword));
    }

    /**
     * 根据部门ID查询用户数。
     *
     * @param deptId 部门ID
     * @return 用户数量
     */
    public int getCountByDeptId(Long deptId) {
        return sysUserMapper.getCountByDeptId(deptId);
    }

    /**
     * 根据部门ID列表查询用户ID列表。
     *
     * @param deptIdList 部门ID列表
     * @return 用户ID列表
     */
    public List<Long> getUserIdListByDeptId(List<Long> deptIdList) {
        return sysUserMapper.getUserIdListByDeptId(deptIdList);
    }
    /**
     * 应用用户数据范围。
     *
     * @param query 查询对象
     */
    private void applyDataScope(SysUserQuery query) {
        UserDetail user = SecurityUser.getUser();
        if (user.getSuperAdmin() == SuperAdminEnum.NO.value()) {
            query.setDeptIdList(sysDeptService.getSubDeptIdList(user.getDeptId()));
            return;
        }
        query.setDeptIdList(null);
    }
}
