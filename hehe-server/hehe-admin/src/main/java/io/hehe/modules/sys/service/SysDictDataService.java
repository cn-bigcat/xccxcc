package io.hehe.modules.sys.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.sys.dto.SysDictDataDTO;
import io.hehe.modules.sys.entity.SysDictDataEntity;
import io.hehe.modules.sys.mapper.SysDictDataMapper;
import io.hehe.modules.sys.query.SysDictDataQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Set;

/**
 * 字典数据服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysDictDataService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("sort", "dict_label", "dict_value");

    /**
     * 字典数据访问对象。
     */
    private final SysDictDataMapper sysDictDataMapper;

    /**
     * 分页查询字典数据。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysDictDataDTO> page(SysDictDataQuery query) {
        Page<SysDictDataEntity> page = PageQueryUtils.build(query, "sort", true, ALLOWED_ORDER_FIELDS);
        Page<SysDictDataEntity> entityPage = sysDictDataMapper.selectPage(page, getWrapper(query));
        return ConvertUtils.sourceToTarget(entityPage, SysDictDataDTO.class);
    }

    /**
     * 根据ID查询字典数据。
     *
     * @param id 字典数据ID
     * @return 字典数据信息
     */
    public SysDictDataDTO get(Long id) {
        SysDictDataEntity entity = sysDictDataMapper.selectById(id);
        return ConvertUtils.sourceToTarget(entity, SysDictDataDTO.class);
    }

    /**
     * 保存字典数据。
     *
     * @param dto 字典数据传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysDictDataDTO dto) {
        SysDictDataEntity entity = ConvertUtils.sourceToTarget(dto, SysDictDataEntity.class);
        sysDictDataMapper.insert(entity);
    }

    /**
     * 更新字典数据。
     *
     * @param dto 字典数据传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDictDataDTO dto) {
        SysDictDataEntity entity = ConvertUtils.sourceToTarget(dto, SysDictDataEntity.class);
        sysDictDataMapper.updateById(entity);
    }

    /**
     * 批量删除字典数据。
     *
     * @param ids 字典数据ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long[] ids) {
        sysDictDataMapper.deleteByIds(Arrays.asList(ids));
    }

    /**
     * 构造查询条件。
     *
     * @param query 查询对象
     * @return 查询条件
     */
    private LambdaQueryWrapper<SysDictDataEntity> getWrapper(SysDictDataQuery query) {
        LambdaQueryWrapper<SysDictDataEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDictDataEntity::getDictTypeId, query.getDictTypeId());
        wrapper.like(StrUtil.isNotBlank(query.getDictLabel()), SysDictDataEntity::getDictLabel, query.getDictLabel());
        wrapper.like(StrUtil.isNotBlank(query.getDictValue()), SysDictDataEntity::getDictValue, query.getDictValue());
        return wrapper;
    }
}
