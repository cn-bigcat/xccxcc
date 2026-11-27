package io.hehe.common.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 对象转换工具：按同名兼容属性在两种模型之间拷贝数据。
 *
 * @author xiaoc
 */
public final class ConvertUtils {
    private static final Logger log = LoggerFactory.getLogger(ConvertUtils.class);

    /**
     * 类属性描述缓存（Introspection 开销较大，按类缓存）
     */
    private static final Map<Class<?>, PropertyDescriptor[]> DESCRIPTOR_CACHE = new ConcurrentHashMap<>();

    private ConvertUtils() {
    }

    /**
     * 单对象转换。
     *
     * @param source     源对象
     * @param targetType 目标类型
     * @param <T>        目标类型
     * @return 转换结果，源为 null 时返回 null
     */
    public static <T> T sourceToTarget(Object source, Class<T> targetType) {
        if (source == null) {
            return null;
        }

        try {
            T target = targetType.getDeclaredConstructor().newInstance();
            copyProperties(source, target);
            return target;
        } catch (ReflectiveOperationException e) {
            log.error("convert to [{}] failed", targetType.getName(), e);
            return null;
        }
    }

    /**
     * 集合转换。
     *
     * @param sourceList 源集合
     * @param targetType 目标类型
     * @param <T>        目标类型
     * @return 转换结果，源为 null 时返回 null
     */
    public static <T> List<T> sourceToTarget(Collection<?> sourceList, Class<T> targetType) {
        if (sourceList == null) {
            return null;
        }

        List<T> targetList = new ArrayList<>(sourceList.size());
        for (Object source : sourceList) {
            targetList.add(sourceToTarget(source, targetType));
        }
        return targetList;
    }

    /**
     * 分页对象转换：保留分页参数与总数，仅转换记录。
     *
     * @param sourcePage 源分页
     * @param targetType 记录目标类型
     * @param <T>        记录目标类型
     * @return 转换结果，源为 null 时返回 null
     */
    public static <T> Page<T> sourceToTarget(Page<?> sourcePage, Class<T> targetType) {
        if (sourcePage == null) {
            return null;
        }

        Page<T> targetPage = new Page<>(sourcePage.getCurrent(), sourcePage.getSize(), sourcePage.getTotal());
        targetPage.setRecords(sourceToTarget(sourcePage.getRecords(), targetType));
        return targetPage;
    }

    /**
     * 将源对象中与目标对象同名且类型兼容的属性拷贝到目标对象。
     */
    private static void copyProperties(Object source, Object target) {
        PropertyDescriptor[] sourceDescriptors = descriptors(source.getClass());
        PropertyDescriptor[] targetDescriptors = descriptors(target.getClass());

        for (PropertyDescriptor targetDescriptor : targetDescriptors) {
            if (targetDescriptor.getWriteMethod() == null) {
                continue;
            }

            PropertyDescriptor sourceDescriptor = findDescriptor(sourceDescriptors, targetDescriptor.getName());
            if (sourceDescriptor == null || sourceDescriptor.getReadMethod() == null) {
                continue;
            }

            Class<?> sourceType = sourceDescriptor.getPropertyType();
            Class<?> targetType = targetDescriptor.getPropertyType();
            if (!targetType.isAssignableFrom(sourceType)) {
                continue;
            }

            try {
                Object value = sourceDescriptor.getReadMethod().invoke(source);
                targetDescriptor.getWriteMethod().invoke(target, value);
            } catch (IllegalAccessException | InvocationTargetException e) {
                log.debug("skip property [{}] while copying", targetDescriptor.getName());
            }
        }
    }

    private static PropertyDescriptor findDescriptor(PropertyDescriptor[] descriptors, String name) {
        for (PropertyDescriptor descriptor : descriptors) {
            if (descriptor.getName().equals(name)) {
                return descriptor;
            }
        }
        return null;
    }

    private static PropertyDescriptor[] descriptors(Class<?> type) {
        return DESCRIPTOR_CACHE.computeIfAbsent(type, key -> {
            try {
                return Introspector.getBeanInfo(key, Object.class).getPropertyDescriptors();
            } catch (IntrospectionException e) {
                return new PropertyDescriptor[0];
            }
        });
    }
}
