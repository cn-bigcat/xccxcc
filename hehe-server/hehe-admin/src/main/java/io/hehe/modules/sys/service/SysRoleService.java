package io.hehe.modules.sys.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.sec.user.SecurityUser;
import io.hehe.modules.sec.user.UserDetail;
import io.hehe.modules.sys.dto.SysRoleDTO;
import io.hehe.modules.sys.entity.SysRoleEntity;
import io.hehe.modules.sys.enums.SuperAdminEnum;
import io.hehe.modules.sys.mapper.SysRoleMapper;
import io.hehe.modules.sys.query.SysRoleQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 角色服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysRoleService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date", "name", "dept_id");

    /**
     * 角色数据访问对象。
     */
    private final SysRoleMapper sysRoleMapper;
    /**
     * 角色菜单关系服务。
     */
    private final SysRoleMenuService sysRoleMenuService;
    /**
     * 角色数据权限服务。
     */
    private final SysRoleDataScopeService sysRoleDataScopeService;
    /**
     * 角色用户关系服务。
     */
    private final SysRoleUserService sysRoleUserService;
    /**
     * 部门服务。
     */
    private final SysDeptService sysDeptService;

    /**
     * 分页查询角色。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysRoleDTO> page(SysRoleQuery query) {
        Page<SysRoleEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        Page<SysRoleEntity> entityPage = sysRoleMapper.selectPage(page, getWrapper(query));
        return ConvertUtils.sourceToTarget(entityPage, SysRoleDTO.class);
    }

    /**
     * 查询角色列表。
     *
     * @param query 查询条件
     * @return 角色列表
     */
    public List<SysRoleDTO> list(SysRoleQuery query) {
        List<SysRoleEntity> entityList = sysRoleMapper.selectList(getWrapper(query));
        return ConvertUtils.sourceToTarget(entityList, SysRoleDTO.class);
    }

    /**
     * 根据ID查询角色。
     *
     * @param id 角色ID
     * @return 角色信息
     */
    public SysRoleDTO get(Long id) {
        SysRoleEntity entity = sysRoleMapper.selectById(id);
        return ConvertUtils.sourceToTarget(entity, SysRoleDTO.class);
    }

    /**
     * 保存角色。
     *
     * @param dto 角色传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysRoleDTO dto) {
        SysRoleEntity entity = ConvertUtils.sourceToTarget(dto, SysRoleEntity.class);
        sysRoleMapper.insert(entity);
        sysRoleMenuService.saveOrUpdate(entity.getId(), dto.getMenuIdList());
        sysRoleDataScopeService.saveOrUpdate(entity.getId(), dto.getDeptIdList());
    }

    /**
     * 更新角色。
     *
     * @param dto 角色传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysRoleDTO dto) {
        SysRoleEntity entity = ConvertUtils.sourceToTarget(dto, SysRoleEntity.class);
        sysRoleMapper.updateById(entity);
        sysRoleMenuService.saveOrUpdate(entity.getId(), dto.getMenuIdList());
        sysRoleDataScopeService.saveOrUpdate(entity.getId(), dto.getDeptIdList());
    }

    /**
     * 批量删除角色。
     *
     * @param ids 角色ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long[] ids) {
        sysRoleMapper.deleteByIds(Arrays.asList(ids));
        sysRoleUserService.deleteByRoleIds(ids);
        sysRoleMenuService.deleteByRoleIds(ids);
        sysRoleDataScopeService.deleteByRoleIds(ids);
    }

    /**
     * 构造查询条件。
     *
     * @param query 查询对象
     * @return 查询条件
     */
    private LambdaQueryWrapper<SysRoleEntity> getWrapper(SysRoleQuery query) {
        LambdaQueryWrapper<SysRoleEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getName()), SysRoleEntity::getName, query.getName());

        UserDetail user = SecurityUser.getUser();
        if (user.getSuperAdmin() == SuperAdminEnum.NO.value()) {
            query.setDeptIdList(sysDeptService.getSubDeptIdList(user.getDeptId()));
            wrapper.in(query.getDeptIdList() != null, SysRoleEntity::getDeptId, query.getDeptIdList());
        }
        return wrapper;
    }
}
