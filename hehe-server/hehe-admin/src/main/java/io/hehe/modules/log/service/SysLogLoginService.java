package io.hehe.modules.log.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.log.dto.SysLogLoginDTO;
import io.hehe.modules.log.entity.SysLogLoginEntity;
import io.hehe.modules.log.mapper.SysLogLoginMapper;
import io.hehe.modules.log.query.SysLogLoginQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 登录日志服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysLogLoginService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date", "status", "creator_name");

    /**
     * 登录日志数据访问对象。
     */
    private final SysLogLoginMapper sysLogLoginMapper;

    /**
     * 分页查询登录日志。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysLogLoginDTO> page(SysLogLoginQuery query) {
        Page<SysLogLoginEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        Page<SysLogLoginEntity> entityPage = sysLogLoginMapper.selectPage(page, getWrapper(query));
        return ConvertUtils.sourceToTarget(entityPage, SysLogLoginDTO.class);
    }

    /**
     * 查询登录日志列表。
     *
     * @param query 查询条件
     * @return 日志列表
     */
    public List<SysLogLoginDTO> list(SysLogLoginQuery query) {
        List<SysLogLoginEntity> entityList = sysLogLoginMapper.selectList(getWrapper(query));
        return ConvertUtils.sourceToTarget(entityList, SysLogLoginDTO.class);
    }

    /**
     * 保存登录日志。
     *
     * @param entity 日志实体
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysLogLoginEntity entity) {
        sysLogLoginMapper.insert(entity);
    }

    /**
     * 构造查询条件。
     *
     * @param query 查询对象
     * @return 查询条件
     */
    private LambdaQueryWrapper<SysLogLoginEntity> getWrapper(SysLogLoginQuery query) {
        LambdaQueryWrapper<SysLogLoginEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(query.getStatus() != null, SysLogLoginEntity::getStatus, query.getStatus());
        wrapper.like(StrUtil.isNotBlank(query.getCreatorName()), SysLogLoginEntity::getCreatorName, query.getCreatorName());
        return wrapper;
    }
}
