package io.hehe.modules.log.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.log.dto.SysLogOperationDTO;
import io.hehe.modules.log.entity.SysLogOperationEntity;
import io.hehe.modules.log.mapper.SysLogOperationMapper;
import io.hehe.modules.log.query.SysLogOperationQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 操作日志服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysLogOperationService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date", "status");

    /**
     * 操作日志数据访问对象。
     */
    private final SysLogOperationMapper sysLogOperationMapper;

    /**
     * 分页查询操作日志。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysLogOperationDTO> page(SysLogOperationQuery query) {
        Page<SysLogOperationEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        Page<SysLogOperationEntity> entityPage = sysLogOperationMapper.selectPage(page, getWrapper(query));
        return ConvertUtils.sourceToTarget(entityPage, SysLogOperationDTO.class);
    }

    /**
     * 查询操作日志列表。
     *
     * @param query 查询条件
     * @return 日志列表
     */
    public List<SysLogOperationDTO> list(SysLogOperationQuery query) {
        List<SysLogOperationEntity> entityList = sysLogOperationMapper.selectList(getWrapper(query));
        return ConvertUtils.sourceToTarget(entityList, SysLogOperationDTO.class);
    }

    /**
     * 保存操作日志。
     *
     * @param entity 日志实体
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysLogOperationEntity entity) {
        sysLogOperationMapper.insert(entity);
    }

    /**
     * 构造查询条件。
     *
     * @param query 查询对象
     * @return 查询条件
     */
    private LambdaQueryWrapper<SysLogOperationEntity> getWrapper(SysLogOperationQuery query) {
        LambdaQueryWrapper<SysLogOperationEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getStatus() != null, SysLogOperationEntity::getStatus, query.getStatus());
        return wrapper;
    }
}
