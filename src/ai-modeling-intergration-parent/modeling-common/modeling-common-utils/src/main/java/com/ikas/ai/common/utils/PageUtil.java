package com.ikas.ai.common.utils;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @program: 分页工具类
 * @description:
 * @author: HXH
 * @create: 2021-10-27 19:35
 **/
public class PageUtil {

    private PageUtil() {

    }

    public static void configPageHelper(Integer pageNum, Integer pageSize, String columnName, String sortOrder, String defaultColumnName, String defaultSortOrder) {
        if (pageNum != null && pageSize != null) {
            PageMethod.startPage(pageNum, pageSize);
            if (StringUtils.isNotBlank(columnName) && StringUtils.isNotBlank(sortOrder)) {
                if (StringUtils.isBlank(defaultColumnName) || StringUtils.isBlank(defaultSortOrder) || columnName.equals(defaultColumnName)) {
                    PageMethod.orderBy(humpToUnderline(columnName) + " " + sortOrder);
                } else {
                    PageMethod.orderBy(humpToUnderline(columnName) + " " + sortOrder + "," + humpToUnderline(defaultColumnName) + " " + defaultSortOrder);
                }
            } else {
                if(StringUtil.isNotBlank(defaultSortOrder)) {
                    PageMethod.orderBy(humpToUnderline(defaultColumnName) + " " + defaultSortOrder);
                }
            }
        }
    }

    public static void configPageHelper(Integer pageNum, Integer pageSize, String columnName, String sortOrder, boolean count) {
        if (pageNum != null && pageSize != null) {
            PageMethod.startPage(pageNum, pageSize, count);
            if (StringUtils.isNotBlank(columnName) && StringUtils.isNotBlank(sortOrder)) {
                PageMethod.orderBy(humpToUnderline(columnName) + " " + sortOrder);
            }
        }
    }

    public static void configPageHelper(Integer pageNum, Integer pageSize) {
        if (pageNum != null && pageSize != null) {
            PageHelper.startPage(pageNum, pageSize);
        }
    }

    public static void configPageHelper(Integer pageNum, Integer pageSize, String orderBy, String defaultOrderBy) {
        if (pageNum != null && pageSize != null) {
            PageHelper.startPage(pageNum, pageSize, StringUtils.isBlank(orderBy) ? defaultOrderBy : orderBy);
        }
    }

    public static void configPageHelperWithSortType(Integer pageNum, Integer pageSize, String orderBy, String sortType) {
        if (ObjectUtils.isEmpty(pageNum)) {
            pageNum = 1;
        }
        if (ObjectUtils.isEmpty(pageSize)) {
            pageSize = 10;
        }
        if (StringUtils.isNotBlank(orderBy)) {
            String order = orderBy + (StringUtils.isNotBlank(sortType) ? " " + sortType : "");
            PageHelper.startPage(pageNum, pageSize, order);
        }else {
            PageHelper.startPage(pageNum, pageSize);
        }
    }

    private static String humpToUnderline(String source) {
        return source.replaceAll("[A-Z]", "_$0").toLowerCase();
    }


    /**
     * 自定义分页查询，当分页插件无效时可以用这个方法
     * @param pageNum
     * @param pageSize
     * @param list
     * @param total
     * @param <T>
     * @return
     */
    public static <T> PageInfo<T> customPageInfo(Integer pageNum, Integer pageSize, List<T> list, Long total){
        PageInfo<T> page = new PageInfo<>();
        int totalPages = 0;
        int start = 0;
        int end = 0;
        page.setPageNum(pageNum);
        page.setPageSize(pageSize);
        page.setList(list);
        page.setTotal(total);
        page.setSize(pageSize);
        //计算获取对应的要显示的数据
        if(total % pageSize == 0){
            totalPages = total.intValue() / pageSize;
        }else {
            totalPages = total.intValue() / pageSize + 1;
        }
        page.setPages(totalPages);
        //初始边界值计算
        if (pageNum == 1){
            start = 0;
            page.setHasPreviousPage(false);
            page.setPrePage(0);
            page.setIsFirstPage(true);
        }else {
            start = pageSize * (pageNum - 1);
            page.setHasPreviousPage(true);
            page.setPrePage(pageNum -1);
            page.setIsFirstPage(false);
        }
        page.setStartRow((pageNum - 1)*pageSize);
        //结束边界值计算
        if ((start + page.getPageSize()) > page.getTotal()){
            end = total.intValue();
            page.setHasNextPage(false);
            page.setIsLastPage(true);
            page.setEndRow(total);
        }else {
            end = start + page.getPageSize();
            page.setHasNextPage(true);
            page.setNextPage(pageNum + 1);
            page.setIsLastPage(false);
            page.setEndRow(pageNum * pageSize);
        }
        if(page.getSize() == 0) {
            page.setStartRow(0);
            page.setEndRow(0);
        } else {
            page.setStartRow(page.getStartRow() + 1);
            page.setEndRow(page.getStartRow()-1 + page.getSize());
        }
        page.setNavigateLastPage(totalPages > pageNum ? pageNum+1 : totalPages);
        return page;
    }

    /**
     * 将PageInfo对象泛型中的Po对象转化为Vo对象
     * @param pageInfoPo PageInfo<Po>对象</>
     * @param mapper 转换函数
     * @param <P> Po类型
     * @param <V> Vo类型
     * @return PageInfo<V>
     */
    public static <P, V> PageInfo<V> convert(PageInfo<P> pageInfoPo, Function<? super P, ? extends V> mapper) {
        List<? extends V> collect = pageInfoPo.getList().stream().map(mapper).collect(Collectors.toList());
        Page<V> page = new Page<>(pageInfoPo.getPageNum(), pageInfoPo.getPageSize());
        page.setTotal(pageInfoPo.getTotal());
        page.addAll(collect);
        return new PageInfo<>(page);
    }


}
