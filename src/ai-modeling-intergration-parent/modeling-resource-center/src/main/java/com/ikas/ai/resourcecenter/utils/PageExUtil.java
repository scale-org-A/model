package com.ikas.ai.resourcecenter.utils;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ikas.ai.common.model.base.PageQuery;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author wuyf
 * @date 2023/7/8 14:48
 */
public class PageExUtil {
    public static void configPageHelper(PageQuery query) {
        setQueryIfNull(query);
        if (StringUtils.isNotBlank(query.getOrderBy())) {
            PageHelper.startPage(query.getPage(), query.getSize(),
                    StrUtil.toUnderlineCase(query.getOrderBy()));
        }else {
            PageHelper.startPage(query.getPage(), query.getSize());
        }
    }
    private static void setQueryIfNull(PageQuery query) {
        if (ObjectUtils.isEmpty(query.getPage())) {
            query.setPage(1);
        }
        if (ObjectUtils.isEmpty(query.getSize())) {
            query.setSize(10);
        }

    }

    public static PageInfo<List<Object>> transPageInfo(int pageNum, int pageSize, Long count, List<List<Object>> data) {
        if(data == null || data.isEmpty()){
            return PageInfo.emptyPageInfo();
        }
        PageInfo<List<Object>> pageInfo = new PageInfo<>(data);
        pageInfo.setTotal(count);
        pageInfo.setPageNum(pageNum);
        pageInfo.setPageSize(pageSize);
        pageInfo.setPages((int) Math.ceil((double) count / pageSize));
        int startRow = pageNum > 0 ? (pageNum - 1) * pageSize : 0;
        int endRow = startRow + pageSize * (pageNum > 0 ? 1 : 0);
        pageInfo.setStartRow(startRow);
        pageInfo.setEndRow(endRow);
        pageInfo.calcByNavigatePages(PageInfo.DEFAULT_NAVIGATE_PAGES);
        return pageInfo;
    }
}
