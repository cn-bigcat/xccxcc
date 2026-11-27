package io.hehe.common.query;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.hehe.common.constant.Constant;

import java.util.Collection;

/**
 * 分页查询工具类，负责根据查询对象构造分页对象
 *
 * @author xiaoc
 */
public final class PageQueryUtils {
    private PageQueryUtils() {
    }

    /**
     * 构造分页对象
     *
     * @param query              分页查询对象
     * @param defaultOrderField  默认排序字段
     * @param asc                默认是否升序
     * @param allowedOrderFields 允许的排序字段
     * @param <T>                记录类型
     * @return 分页对象
     */
    public static <T> Page<T> build(PageQuery query, String defaultOrderField, boolean asc,
                                    Collection<String> allowedOrderFields) {
        Page<T> page = new Page<>(query.getPage(), query.getLimit());
        String orderField = query.getOrderField();
        String order = query.getOrder();

        if (StrUtil.isNotBlank(orderField)
                && isAllowed(orderField, allowedOrderFields)
                && StrUtil.isNotBlank(order)) {
            if (Constant.ASC.equalsIgnoreCase(order)) {
                page.addOrder(OrderItem.asc(orderField));
            } else {
                page.addOrder(OrderItem.desc(orderField));
            }
            return page;
        }

        if (StrUtil.isBlank(defaultOrderField)) {
            return page;
        }

        if (asc) {
            page.addOrder(OrderItem.asc(defaultOrderField));
        } else {
            page.addOrder(OrderItem.desc(defaultOrderField));
        }

        return page;
    }

    /**
     * 判断排序字段是否被允许
     *
     * @param orderField         排序字段
     * @param allowedOrderFields 允许字段集合
     * @return true表示允许
     */
    private static boolean isAllowed(String orderField, Collection<String> allowedOrderFields) {
        return allowedOrderFields != null && allowedOrderFields.contains(orderField);
    }
}
