package io.hehe.modules.sys.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.exception.HeheException;
import io.hehe.common.query.PageQueryUtils;
import io.hehe.common.utils.ConvertUtils;
import io.hehe.common.utils.JsonUtils;
import io.hehe.modules.sys.dto.SysParamsDTO;
import io.hehe.modules.sys.entity.SysParamsEntity;
import io.hehe.modules.sys.mapper.SysParamsMapper;
import io.hehe.modules.sys.query.SysParamsQuery;
import io.hehe.modules.sys.redis.SysParamsRedis;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 参数管理服务。
 *
 * @author xiaoc
 */
@Service
@AllArgsConstructor
public class SysParamsService {
    /**
     * 允许排序的字段。
     */
    private static final Set<String> ALLOWED_ORDER_FIELDS = Set.of("create_date", "param_code");

    /**
     * 参数数据访问对象。
     */
    private final SysParamsMapper sysParamsMapper;
    /**
     * 参数缓存。
     */
    private final SysParamsRedis sysParamsRedis;

    /**
     * 分页查询参数。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    public Page<SysParamsDTO> page(SysParamsQuery query) {
        Page<SysParamsEntity> page = PageQueryUtils.build(query, Constant.CREATE_DATE, false, ALLOWED_ORDER_FIELDS);
        Page<SysParamsEntity> entityPage = sysParamsMapper.selectPage(page, getWrapper(query));

        return ConvertUtils.sourceToTarget(entityPage, SysParamsDTO.class);
    }

    /**
     * 查询参数列表。
     *
     * @param query 查询条件
     * @return 参数列表
     */
    public List<SysParamsDTO> list(SysParamsQuery query) {
        List<SysParamsEntity> entityList = sysParamsMapper.selectList(getWrapper(query));
        return ConvertUtils.sourceToTarget(entityList, SysParamsDTO.class);
    }

    /**
     * 根据ID查询参数。
     *
     * @param id 参数ID
     * @return 参数信息
     */
    public SysParamsDTO get(Long id) {
        SysParamsEntity entity = sysParamsMapper.selectById(id);
        return ConvertUtils.sourceToTarget(entity, SysParamsDTO.class);
    }

    /**
     * 保存参数。
     *
     * @param dto 参数传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void save(SysParamsDTO dto) {
        SysParamsEntity entity = ConvertUtils.sourceToTarget(dto, SysParamsEntity.class);
        sysParamsMapper.insert(entity);
        sysParamsRedis.set(entity.getParamCode(), entity.getParamValue());
    }

    /**
     * 更新参数。
     *
     * @param dto 参数传输对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(SysParamsDTO dto) {
        SysParamsEntity entity = ConvertUtils.sourceToTarget(dto, SysParamsEntity.class);
        sysParamsMapper.updateById(entity);
        sysParamsRedis.set(entity.getParamCode(), entity.getParamValue());
    }

    /**
     * 批量删除参数。
     *
     * @param ids 参数ID数组
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long[] ids) {
        List<String> paramCodeList = sysParamsMapper.getParamCodeList(ids);
        String[] paramCodes = paramCodeList.toArray(new String[0]);
        sysParamsRedis.delete(paramCodes);
        sysParamsMapper.deleteByIds(Arrays.asList(ids));
    }

    /**
     * 根据参数编码获取参数值。
     *
     * @param paramCode 参数编码
     * @return 参数值
     */
    public String getValue(String paramCode) {
        String paramValue = sysParamsRedis.get(paramCode);
        if (paramValue == null) {
            paramValue = sysParamsMapper.getValueByCode(paramCode);
            sysParamsRedis.set(paramCode, paramValue);
        }
        return paramValue;
    }

    /**
     * 根据参数编码获取参数对象。
     *
     * @param paramCode 参数编码
     * @param clazz 对象类型
     * @return 参数对象
     * @param <T> 参数对象类型
     */
    public <T> T getValueObject(String paramCode, Class<T> clazz) {
        String paramValue = getValue(paramCode);
        if (StrUtil.isNotBlank(paramValue)) {
            return JsonUtils.parseObject(paramValue, clazz);
        }

        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            throw new HeheException(ErrorCode.PARAMS_GET_ERROR);
        }
    }

    /**
     * 根据参数编码更新参数值。
     *
     * @param paramCode 参数编码
     * @param paramValue 参数值
     * @return 更新条数
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateValueByCode(String paramCode, String paramValue) {
        int count = sysParamsMapper.updateValueByCode(paramCode, paramValue);
        sysParamsRedis.set(paramCode, paramValue);
        return count;
    }

    /**
     * 构造查询条件。
     *
     * @param query 查询对象
     * @return 查询条件
     */
    private LambdaQueryWrapper<SysParamsEntity> getWrapper(SysParamsQuery query) {
        LambdaQueryWrapper<SysParamsEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysParamsEntity::getParamType, 1);
        wrapper.like(StrUtil.isNotBlank(query.getParamCode()), SysParamsEntity::getParamCode, query.getParamCode());
        return wrapper;
    }
}
