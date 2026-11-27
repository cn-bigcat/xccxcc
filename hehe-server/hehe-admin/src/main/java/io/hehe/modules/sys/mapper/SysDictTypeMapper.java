package io.hehe.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.hehe.modules.sys.entity.DictType;
import io.hehe.modules.sys.entity.SysDictTypeEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 字典类型
 *
 * @author xiaoc
 */
@Mapper
public interface SysDictTypeMapper extends BaseMapper<SysDictTypeEntity> {

    /**
     * 字典类型列表
     */
    List<DictType> getDictTypeList();

}
