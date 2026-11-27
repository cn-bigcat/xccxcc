package io.hehe.modules.sys.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.hehe.modules.sys.entity.DictData;
import io.hehe.modules.sys.entity.SysDictDataEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 字典数据
 *
 * @author xiaoc
 */
@Mapper
public interface SysDictDataMapper extends BaseMapper<SysDictDataEntity> {

    /**
     * 字典数据列表
     */
    List<DictData> getDictDataList();
}
