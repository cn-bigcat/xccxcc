package io.hehe.common.validator;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import io.hehe.common.exception.ErrorCode;
import io.hehe.common.exception.HeheException;

import java.util.List;
import java.util.Map;

/**
 * 断言工具：条件不满足时抛出 {@link HeheException}。
 *
 * @author xiaoc
 */
public final class AssertUtils {

    private AssertUtils() {
    }

    /**
     * 断言字符串非空白
     */
    public static void isBlank(String str, String... params) {
        isBlank(str, ErrorCode.NOT_NULL, params);
    }

    public static void isBlank(String str, Integer code, String... params) {
        if (code == null) {
            throw new HeheException(ErrorCode.NOT_NULL, "code");
        }
        if (StrUtil.isBlank(str)) {
            throw new HeheException(code, params);
        }
    }

    /**
     * 断言对象非空
     */
    public static void isNull(Object object, String... params) {
        isNull(object, ErrorCode.NOT_NULL, params);
    }

    public static void isNull(Object object, Integer code, String... params) {
        if (code == null) {
            throw new HeheException(ErrorCode.NOT_NULL, "code");
        }
        if (object == null) {
            throw new HeheException(code, params);
        }
    }

    /**
     * 断言数组非空
     */
    public static void isArrayEmpty(Object[] array, String... params) {
        isArrayEmpty(array, ErrorCode.NOT_NULL, params);
    }

    public static void isArrayEmpty(Object[] array, Integer code, String... params) {
        if (code == null) {
            throw new HeheException(ErrorCode.NOT_NULL, "code");
        }
        if (ArrayUtil.isEmpty(array)) {
            throw new HeheException(code, params);
        }
    }

    /**
     * 断言列表非空
     */
    public static void isListEmpty(List<?> list, String... params) {
        isListEmpty(list, ErrorCode.NOT_NULL, params);
    }

    public static void isListEmpty(List<?> list, Integer code, String... params) {
        if (code == null) {
            throw new HeheException(ErrorCode.NOT_NULL, "code");
        }
        if (CollUtil.isEmpty(list)) {
            throw new HeheException(code, params);
        }
    }

    /**
     * 断言 Map 非空
     */
    public static void isMapEmpty(Map<?, ?> map, String... params) {
        isMapEmpty(map, ErrorCode.NOT_NULL, params);
    }

    public static void isMapEmpty(Map<?, ?> map, Integer code, String... params) {
        if (code == null) {
            throw new HeheException(ErrorCode.NOT_NULL, "code");
        }
        if (MapUtil.isEmpty(map)) {
            throw new HeheException(code, params);
        }
    }
}
