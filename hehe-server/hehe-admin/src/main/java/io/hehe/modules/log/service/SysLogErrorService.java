package io.hehe.modules.log.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.log.dto.SysLogErrorDTO;
import io.hehe.modules.log.entity.SysLogErrorEntity;
import io.hehe.modules.log.mapper.SysLogErrorMapper;
import io.hehe.modules.log.query.SysLogErrorQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 异常日志服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysLogErrorService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date");

    /**
     * 异常日志数据访问对象。
     */
    private final SysLogErrorMapper sysLogErrorMapper;

    /**
     * 分页查询异常日志。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysLogErrorDTO> page(SysLogErrorQuery query) {
        Page<SysLogErrorEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        Page<SysLogErrorEntity> entityPage = sysLogErrorMapper.selectPage(page, getWrapper());
        return ConvertUtils.sourceToTarget(entityPage, SysLogErrorDTO.class);
    }

    /**
     * 查询异常日志列表。
     *
     * @param query 查询条件
     * @return 日志列表
     */
    public List<SysLogErrorDTO> list(SysLogErrorQuery query) {
        List<SysLogErrorEntity> entityList = sysLogErrorMapper.selectList(getWrapper());
        return ConvertUtils.sourceToTarget(entityList, SysLogErrorDTO.class);
    }

    /**
     * 保存异常日志。
     *
     * @param entity 日志实体
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysLogErrorEntity entity) {
        sysLogErrorMapper.insert(entity);
    }

    /**
     * 构造查询条件。
     *
     * @return 查询条件
     */
    private LambdaQueryWrapper<SysLogErrorEntity> getWrapper() {
        return new LambdaQueryWrapper<>();
    }
}
