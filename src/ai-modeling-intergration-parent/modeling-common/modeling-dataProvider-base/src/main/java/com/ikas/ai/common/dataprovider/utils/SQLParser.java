package com.ikas.ai.common.dataprovider.utils;

import java.util.ArrayList;
import java.util.List;

import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.*;
import net.sf.jsqlparser.util.TablesNamesFinder;

@Slf4j
public class SQLParser {

    public static List<String> parseTableNames(String sql) throws JSQLParserException {
        Statement statement = null;
        try {
            statement = CCJSqlParserUtil.parse(sql);
        } catch (JSQLParserException e) {
            e.printStackTrace();
        }
        // 获取table
        TablesNamesFinder tablesNamesFinder = new TablesNamesFinder();
        List<String> tableList = tablesNamesFinder.getTableList(statement);
        log.info("tableList:{}", JSON.toJSONString(tableList));

        // 获取 join中的table
        Select selectStatement = (Select) statement;
        PlainSelect plain = (PlainSelect) selectStatement.getSelectBody();
        List<Join> joinList = plain.getJoins();
        List<String> tablewithjoin = new ArrayList<>();
        if (joinList != null) {
            for (int i = 0; i < joinList.size(); i++) {
                tablewithjoin.add(joinList.get(i).toString());
            }
        }
        log.info("tablewithjoin:{}", JSON.toJSONString(tablewithjoin));

        // 获取 where条件
        Expression where_expression = plain.getWhere();
        String whereStr = where_expression.toString();
        log.info("whereStr:{}", whereStr);

        // 获取group by
        List<Expression> GroupByColumnReferences = plain.getGroupBy().getGroupingSets();
        List<String> groupBys = new ArrayList<>();
        if (GroupByColumnReferences != null) {
            for (int i = 0; i < GroupByColumnReferences.size(); i++) {
                groupBys.add(GroupByColumnReferences.get(i).toString());
            }
        }

        log.info("str_groupby:{}", JSON.toJSONString(groupBys));

        // 获取order by
        List<OrderByElement> OrderByElements = plain.getOrderByElements();
        List<String> orderBys = new ArrayList<>();
        if (OrderByElements != null) {
            for (int i = 0; i < OrderByElements.size(); i++) {
                orderBys.add(OrderByElements.get(i).toString());
            }
        }
        log.info("str_orderby:{}", JSON.toJSONString(orderBys));
        return null;
    }

    public static void main(String[] args) throws JSQLParserException {
        String sql = "SELECT u.id,u.NAME,o.d,a.money FROM USER u,ORDERs o LEFT JOIN account a ON a.id=u.uid WHERE u.id=o.uid GROUP BY u.id,u.NAME ORDER BY u.id";
        parseTableNames(sql);
    }
}