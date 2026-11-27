package io.hehe.modules.sys.service;

import com.qiniu.util.StringUtils;
import io.hehe.common.constant.Constant;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.exception.HeheException;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.common.utils.TreeUtils;
import io.hehe.modules.sec.user.SecurityUser;
import io.hehe.modules.sec.user.UserDetail;
import io.hehe.modules.sys.dto.SysDeptDTO;
import io.hehe.modules.sys.entity.SysDeptEntity;
import io.hehe.modules.sys.enums.SuperAdminEnum;
import io.hehe.modules.sys.mapper.SysDeptMapper;
import io.hehe.modules.sys.mapper.SysUserMapper;
import io.hehe.modules.sys.query.SysDeptQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 部门管理服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysDeptService {
    /**
     * 部门数据访问对象。
     */
    private final SysDeptMapper sysDeptMapper;
    /**
     * 用户数据访问对象。
     */
    private final SysUserMapper sysUserMapper;

    /**
     * 查询部门树列表。
     *
     * @param query 查询条件
     * @return 部门树
     */
    public List<SysDeptDTO> list(SysDeptQuery query) {
        UserDetail user = SecurityUser.getUser();
        if (user.getSuperAdmin() == SuperAdminEnum.NO.value()) {
            query.setDeptIdList(getSubDeptIdList(user.getDeptId()));
        }

        List<SysDeptEntity> entityList = sysDeptMapper.getList(query);
        List<SysDeptDTO> dtoList = ConvertUtils.sourceToTarget(entityList, SysDeptDTO.class);
        return TreeUtils.build(dtoList);
    }

    /**
     * 根据ID查询部门。
     *
     * @param id 部门ID
     * @return 部门信息
     */
    public SysDeptDTO get(Long id) {
        if (id == null) {
            return null;
        }

        SysDeptEntity entity = sysDeptMapper.getById(id);
        return ConvertUtils.sourceToTarget(entity, SysDeptDTO.class);
    }

    /**
     * 保存部门。
     *
     * @param dto 部门传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysDeptDTO dto) {
        SysDeptEntity entity = ConvertUtils.sourceToTarget(dto, SysDeptEntity.class);
        entity.setPids(getPidList(entity.getPid()));
        sysDeptMapper.insert(entity);
    }

    /**
     * 更新部门。
     *
     * @param dto 部门传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDeptDTO dto) {
        SysDeptEntity entity = ConvertUtils.sourceToTarget(dto, SysDeptEntity.class);
        if (entity.getId().equals(entity.getPid())) {
            throw new HeheException(ErrorCode.SUPERIOR_DEPT_ERROR);
        }

        List<Long> subDeptList = getSubDeptIdList(entity.getId());
        if (subDeptList.contains(entity.getPid())) {
            throw new HeheException(ErrorCode.SUPERIOR_DEPT_ERROR);
        }

        entity.setPids(getPidList(entity.getPid()));
        sysDeptMapper.updateById(entity);
    }

    /**
     * 删除部门。
     *
     * @param id 部门ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        List<Long> subList = getSubDeptIdList(id);
        if (subList.size() > 1) {
            throw new HeheException(ErrorCode.DEPT_SUB_DELETE_ERROR);
        }

        int count = sysUserMapper.getCountByDeptId(id);
        if (count > 0) {
            throw new HeheException(ErrorCode.DEPT_USER_DELETE_ERROR);
        }

        sysDeptMapper.deleteById(id);
    }

    /**
     * 根据部门ID获取本部门及子部门ID列表。
     *
     * @param id 部门ID
     * @return 部门ID列表
     */
    public List<Long> getSubDeptIdList(Long id) {
        List<Long> deptIdList = sysDeptMapper.getSubDeptIdList("%" + id + "%");
        deptIdList.add(id);
        return deptIdList;
    }

    /**
     * 获取所有上级部门ID。
     *
     * @param pid 上级ID
     * @return 上级部门ID串
     */
    private String getPidList(Long pid) {
        if (Constant.DEPT_ROOT.equals(pid)) {
            return Constant.DEPT_ROOT + "";
        }

        List<SysDeptEntity> deptList = sysDeptMapper.getIdAndPidList();
        Map<Long, SysDeptEntity> map = new HashMap<>(deptList.size());
        for (SysDeptEntity entity : deptList) {
            map.put(entity.getId(), entity);
        }

        List<Long> pidList = new ArrayList<>();
        getPidTree(pid, map, pidList);
        return StringUtils.join(pidList, ",");
    }

    /**
     * 递归获取上级部门树。
     *
     * @param pid 上级ID
     * @param map 部门映射
     * @param pidList 上级部门ID列表
     */
    private void getPidTree(Long pid, Map<Long, SysDeptEntity> map, List<Long> pidList) {
        if (Constant.DEPT_ROOT.equals(pid)) {
            return;
        }

        SysDeptEntity parent = map.get(pid);
        if (parent != null) {
            getPidTree(parent.getPid(), map, pidList);
        }

        pidList.add(pid);
    }
}
