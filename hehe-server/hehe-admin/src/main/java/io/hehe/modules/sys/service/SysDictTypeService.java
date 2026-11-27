package io.hehe.modules.sys.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.modules.sys.dto.SysDictTypeDTO;
import io.hehe.modules.sys.entity.DictData;
import io.hehe.modules.sys.entity.DictType;
import io.hehe.modules.sys.entity.SysDictTypeEntity;
import io.hehe.modules.sys.mapper.SysDictDataMapper;
import io.hehe.modules.sys.mapper.SysDictTypeMapper;
import io.hehe.modules.sys.query.SysDictTypeQuery;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 字典类型服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysDictTypeService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("sort", "dict_type", "dict_name");

    /**
     * 字典类型数据访问对象。
     */
    private final SysDictTypeMapper sysDictTypeMapper;
    /**
     * 字典数据数据访问对象。
     */
    private final SysDictDataMapper sysDictDataMapper;

    /**
     * 分页查询字典类型。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysDictTypeDTO> page(SysDictTypeQuery query) {
        Page<SysDictTypeEntity> page = PageQueryUtils.build(query, "sort", true, ALLOWED_ORDER_FIELDS);
        Page<SysDictTypeEntity> entityPage = sysDictTypeMapper.selectPage(page, getWrapper(query));
        return ConvertUtils.sourceToTarget(entityPage, SysDictTypeDTO.class);
    }

    /**
     * 根据ID查询字典类型。
     *
     * @param id 字典类型ID
     * @return 字典类型信息
     */
    public SysDictTypeDTO get(Long id) {
        SysDictTypeEntity entity = sysDictTypeMapper.selectById(id);
        return ConvertUtils.sourceToTarget(entity, SysDictTypeDTO.class);
    }

    /**
     * 保存字典类型。
     *
     * @param dto 字典类型传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysDictTypeDTO dto) {
        SysDictTypeEntity entity = ConvertUtils.sourceToTarget(dto, SysDictTypeEntity.class);
        sysDictTypeMapper.insert(entity);
    }

    /**
     * 更新字典类型。
     *
     * @param dto 字典类型传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysDictTypeDTO dto) {
        SysDictTypeEntity entity = ConvertUtils.sourceToTarget(dto, SysDictTypeEntity.class);
        sysDictTypeMapper.updateById(entity);
    }

    /**
     * 批量删除字典类型。
     *
     * @param ids 字典类型ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long[] ids) {
        sysDictTypeMapper.deleteByIds(Arrays.asList(ids));
    }

    /**
     * 获取全部字典数据。
     *
     * @return 字典列表
     */
    public List<DictType> getAllList() {
        List<DictType> typeList = sysDictTypeMapper.getDictTypeList();
        List<DictData> dataList = sysDictDataMapper.getDictDataList();
        for (DictType type : typeList) {
            for (DictData data : dataList) {
                if (type.getId().equals(data.getDictTypeId())) {
                    type.getDataList().add(data);
                }
            }
        }
        return typeList;
    }

    /**
     * 构造查询条件。
     *
     * @param query 查询对象
     * @return 查询条件
     */
    private LambdaQueryWrapper<SysDictTypeEntity> getWrapper(SysDictTypeQuery query) {
        LambdaQueryWrapper<SysDictTypeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(query.getDictType()), SysDictTypeEntity::getDictType, query.getDictType());
        wrapper.like(StrUtil.isNotBlank(query.getDictName()), SysDictTypeEntity::getDictName, query.getDictName());
        return wrapper;
    }
}
