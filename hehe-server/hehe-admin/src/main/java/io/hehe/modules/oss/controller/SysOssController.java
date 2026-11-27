package io.hehe.modules.oss.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.io.file.FileNameUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.admin.annotation.LogOperation;
import io.hehe.admin.validator.group.AliyunGroup;
import io.hehe.admin.validator.group.QcloudGroup;
import io.hehe.admin.validator.group.QiniuGroup;
import io.hehe.common.constant.Constant;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.utils.JsonUtils;
import io.hehe.common.utils.Result;
import io.hehe.common.validator.ValidatorUtils;
import io.hehe.modules.oss.cloud.CloudStorageConfig;
import io.hehe.modules.oss.cloud.OSSFactory;
import io.hehe.modules.oss.entity.SysOssEntity;
import io.hehe.modules.oss.query.SysOssQuery;
import io.hehe.modules.oss.service.SysOssService;
import io.hehe.modules.sys.service.SysParamsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 文件上传
 *
 * @author xiaoc
 */
@RestController
@RequestMapping("sys/oss")
@Tag(name = "文件上传")
@AllArgsConstructor
public class SysOssController {
    private final SysOssService sysOssService;
    private final SysParamsService sysParamsService;

    private final static String KEY = Constant.CLOUD_STORAGE_CONFIG_KEY;

    @GetMapping("page")
    @Operation(summary = "分页")
    @SaCheckPermission("sys:oss:all")
    public Result<Page<SysOssEntity>> page(@Valid SysOssQuery query) {
        Page<SysOssEntity> page = sysOssService.page(query);

        return new Result<Page<SysOssEntity>>().ok(page);
    }

    @GetMapping("info")
    @Operation(summary = "云存储配置信息")
    @SaCheckPermission("sys:oss:all")
    public Result<CloudStorageConfig> info() {
        CloudStorageConfig config = sysParamsService.getValueObject(KEY, CloudStorageConfig.class);

        return new Result<CloudStorageConfig>().ok(config);
    }

    @PostMapping
    @Operation(summary = "保存云存储配置信息")
    @LogOperation("保存云存储配置信息")
    @SaCheckPermission("sys:oss:all")
    public Result<Void> saveConfig(@RequestBody CloudStorageConfig config) {
        //校验类型
        ValidatorUtils.validateEntity(config);

        if (config.getType() == Constant.CloudService.QINIU.getValue()) {
            //校验七牛数据
            ValidatorUtils.validateEntity(config, QiniuGroup.class);
        } else if (config.getType() == Constant.CloudService.ALIYUN.getValue()) {
            //校验阿里云数据
            ValidatorUtils.validateEntity(config, AliyunGroup.class);
        } else if (config.getType() == Constant.CloudService.QCLOUD.getValue()) {
            //校验腾讯云数据
            ValidatorUtils.validateEntity(config, QcloudGroup.class);
        }

        sysParamsService.updateValueByCode(KEY, JsonUtils.toJsonString(config));

        return new Result<>();
    }

    @PostMapping("upload")
    @Operation(summary = "上传文件")
    @SaCheckPermission("sys:oss:all")
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) throws Exception {
        if (file.isEmpty()) {
            return new Result<Map<String, Object>>().error(ErrorCode.UPLOAD_FILE_EMPTY);
        }

        //上传文件
        String suffix = FileNameUtil.getSuffix(file.getOriginalFilename());
        String url = Objects.requireNonNull(OSSFactory.build()).uploadSuffix(file.getBytes(), suffix);

        //保存文件信息
        SysOssEntity ossEntity = new SysOssEntity();
        ossEntity.setUrl(url);
        ossEntity.setCreateDate(new Date());
        sysOssService.save(ossEntity);

        Map<String, Object> data = new HashMap<>(1);
        data.put("src", url);

        return new Result<Map<String, Object>>().ok(data);
    }

    @DeleteMapping
    @Operation(summary = "删除")
    @LogOperation("删除")
    @SaCheckPermission("sys:oss:all")
    public Result<Void> delete(@RequestBody Long[] ids) {
        sysOssService.delete(ids);

        return new Result<>();
    }

}

