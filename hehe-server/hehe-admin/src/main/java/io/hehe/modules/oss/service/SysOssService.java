package io.hehe.modules.oss.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.modules.oss.entity.SysOssEntity;
import io.hehe.modules.oss.mapper.SysOssMapper;
import io.hehe.modules.oss.query.SysOssQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Set;

/**
 * 文件上传服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysOssService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date");

    /**
     * OSS 数据访问对象。
     */
    private final SysOssMapper sysOssMapper;

    /**
     * 分页查询文件列表。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysOssEntity> page(SysOssQuery query) {
        Page<SysOssEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        return sysOssMapper.selectPage(page, new QueryWrapper<>());
    }

    /**
     * 保存文件信息。
     *
     * @param entity 文件实体
     */
    public void save(SysOssEntity entity) {
        sysOssMapper.insert(entity);
    }

    /**
     * 批量删除文件信息。
     *
     * @param ids 文件ID数组
     */
    public void delete(Long[] ids) {
        sysOssMapper.deleteByIds(Arrays.asList(ids));
    }
}
