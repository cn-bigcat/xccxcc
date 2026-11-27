package io.hehe.admin.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.core.util.URLUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.converters.longconverter.LongStringConverter;
import com.alibaba.excel.util.DateUtils;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.BeanUtils;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.alibaba.excel.util.DateUtils.DATE_FORMAT_10;

/**
 * Excel 导出工具类，负责导出对象列表并支持按目标类型转换后导出。
 *
 * @author xiaoc
 */
public final class ExcelUtils {
    /**
     * 工具类不允许实例化。
     */
    private ExcelUtils() {
    }

    /**
     * 直接按指定对象类型导出 Excel。
     *
     * @param response  HTTP 响应对象
     * @param fileName  导出文件名，为空时默认使用当前时间
     * @param sheetName Sheet 名称
     * @param list      导出数据
     * @param pojoClass Excel 行对象类型
     * @throws IOException 写出响应流异常
     */
    public static void exportExcel(HttpServletResponse response, String fileName, String sheetName, List<?> list,
                                   Class<?> pojoClass) throws IOException {
        if (StrUtil.isBlank(fileName)) {
            // 默认使用当前时间作为导出文件名
            fileName = DateUtils.format(new Date(),DATE_FORMAT_10);
        }

        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("UTF-8");
        fileName = URLUtil.encode(fileName, StandardCharsets.UTF_8);
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        EasyExcel.write(response.getOutputStream(), pojoClass).registerConverter(new LongStringConverter()).sheet(sheetName).doWrite(list);
    }

    /**
     * 先将源对象列表复制为目标类型列表，再导出 Excel。
     *
     * @param response    HTTP 响应对象
     * @param fileName    导出文件名，为空时默认使用当前时间
     * @param sheetName   Sheet 名称
     * @param sourceList  原始数据列表
     * @param targetClass 目标导出对象类型
     * @param <T>         目标导出对象类型
     * @throws IOException                   写出响应流异常
     * @throws ReflectiveOperationException 目标对象实例化异常
     */
    public static <T> void exportExcelToTarget(HttpServletResponse response, String fileName, String sheetName, List<?> sourceList,
                                               Class<T> targetClass) throws IOException, ReflectiveOperationException {
        List<T> targetList = new ArrayList<>(sourceList.size());
        for (Object source : sourceList) {
            T target = instantiateTarget(targetClass);
            BeanUtils.copyProperties(source, target);
            targetList.add(target);
        }

        exportExcel(response, fileName, sheetName, targetList, targetClass);
    }

    /**
     * 创建目标导出对象实例。
     *
     * @param targetClass 目标类型
     * @param <T>         目标类型
     * @return 目标对象实例
     * @throws ReflectiveOperationException 反射创建异常
     */
    private static <T> T instantiateTarget(Class<T> targetClass) throws ReflectiveOperationException {
        try {
            return targetClass.getDeclaredConstructor().newInstance();
        } catch (InvocationTargetException e) {
            Throwable targetException = e.getTargetException();
            if (targetException instanceof ReflectiveOperationException) {
                throw (ReflectiveOperationException) targetException;
            }
            throw e;
        }
    }
}

