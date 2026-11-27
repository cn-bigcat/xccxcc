package io.hehe.modules.oss.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.hehe.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 文件上传
 * 
 * @author xiaoc
 */
@Data
@EqualsAndHashCode(callSuper=false)
@TableName("sys_oss")
public class SysOssEntity extends BaseEntity {
	@Serial
    private static final long serialVersionUID = 1L;

	/**
	 * URL地址
	 */
	private String url;

}