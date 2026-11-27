package io.hehe.modules.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.hehe.modules.log.entity.SysLogLoginEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志
 *
 * @author xiaoc
 * @since 1.0.0
 */
@Mapper
public interface SysLogLoginMapper extends BaseMapper<SysLogLoginEntity> {
	
}
