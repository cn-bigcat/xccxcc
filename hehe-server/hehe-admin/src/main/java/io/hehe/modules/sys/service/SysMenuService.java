package io.hehe.modules.sys.service;

import io.hehe.common.constant.Constant;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.exception.HeheException;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.common.utils.TreeUtils;
import io.hehe.modules.sec.user.UserDetail;
import io.hehe.modules.sys.dto.SysMenuDTO;
import io.hehe.modules.sys.entity.SysMenuEntity;
import io.hehe.modules.sys.enums.SuperAdminEnum;
import io.hehe.modules.sys.mapper.SysMenuMapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 菜单管理服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysMenuService {
    /**
     * 菜单数据访问对象。
     */
    private final SysMenuMapper sysMenuMapper;
    /**
     * 角色菜单关系服务。
     */
    private final SysRoleMenuService sysRoleMenuService;

    /**
     * 根据ID查询菜单。
     *
     * @param id 菜单ID
     * @return 菜单信息
     */
    public SysMenuDTO get(Long id) {
        SysMenuEntity entity = sysMenuMapper.getById(id);
        return ConvertUtils.sourceToTarget(entity, SysMenuDTO.class);
    }

    /**
     * 保存菜单。
     *
     * @param dto 菜单传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysMenuDTO dto) {
        SysMenuEntity entity = ConvertUtils.sourceToTarget(dto, SysMenuEntity.class);
        sysMenuMapper.insert(entity);
    }

    /**
     * 更新菜单。
     *
     * @param dto 菜单传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysMenuDTO dto) {
        SysMenuEntity entity = ConvertUtils.sourceToTarget(dto, SysMenuEntity.class);
        if (entity.getId().equals(entity.getPid())) {
            throw new HeheException(ErrorCode.SUPERIOR_MENU_ERROR);
        }
        sysMenuMapper.updateById(entity);
    }

    /**
     * 删除菜单。
     *
     * @param id 菜单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        sysMenuMapper.deleteById(id);
        sysRoleMenuService.deleteByMenuId(id);
    }

    /**
     * 查询全部菜单列表。
     *
     * @param menuType 菜单类型
     * @return 菜单列表
     */
    public List<SysMenuDTO> getAllMenuList(Integer menuType) {
        List<SysMenuEntity> menuList = sysMenuMapper.getMenuList(menuType);
        List<SysMenuDTO> dtoList = ConvertUtils.sourceToTarget(menuList, SysMenuDTO.class);
        return TreeUtils.build(dtoList, Constant.MENU_ROOT);
    }

    /**
     * 查询用户菜单列表。
     *
     * @param user 用户信息
     * @param menuType 菜单类型
     * @return 菜单列表
     */
    public List<SysMenuDTO> getUserMenuList(UserDetail user, Integer menuType) {
        List<SysMenuEntity> menuList;
        if (user.getSuperAdmin() == SuperAdminEnum.YES.value()) {
            menuList = sysMenuMapper.getMenuList(menuType);
        } else {
            menuList = sysMenuMapper.getUserMenuList(user.getId(), menuType);
        }

        List<SysMenuDTO> dtoList = ConvertUtils.sourceToTarget(menuList, SysMenuDTO.class);
        return TreeUtils.build(dtoList);
    }

    /**
     * 根据父菜单查询子菜单。
     *
     * @param pid 父菜单ID
     * @return 子菜单列表
     */
    public List<SysMenuDTO> getListPid(Long pid) {
        List<SysMenuEntity> menuList = sysMenuMapper.getListPid(pid);
        return ConvertUtils.sourceToTarget(menuList, SysMenuDTO.class);
    }
}
