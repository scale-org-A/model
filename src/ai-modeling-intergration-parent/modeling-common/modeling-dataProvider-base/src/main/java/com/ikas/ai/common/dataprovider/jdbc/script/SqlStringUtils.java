
package com.ikas.ai.common.dataprovider.jdbc.script;

import com.google.common.collect.Iterables;
import com.ikas.ai.common.dataprovider.enums.ValueType;
import com.ikas.ai.common.dataprovider.jdbc.SqlSplitter;
import com.ikas.ai.common.dataprovider.model.ScriptVariable;
import com.ikas.ai.common.dataprovider.utils.ReflectUtils;
import jdk.nashorn.internal.parser.TokenType;
import org.apache.calcite.avatica.util.Quoting;
import org.apache.calcite.config.Lex;
import org.apache.calcite.sql.SqlDialect;
import org.apache.calcite.sql.advise.SqlSimpleParser;
import org.apache.calcite.sql.parser.SqlParser;
import org.apache.calcite.sql.parser.SqlParserPos;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.CharUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SqlStringUtils {

    public static final String REG_SQL_SINGLE_LINE_COMMENT = "-{2,}.*([\r\n])";

    public static final String REG_SQL_MULTI_LINE_COMMENT = "/\\*+[\\s\\S]*\\*+/";

    public static final String REG_WITH_SQL_FRAGMENT = "((?i)WITH[\\s\\S]+(?i)AS?\\s*\\([\\s\\S]+\\))\\s*(?i)SELECT";

    /**
     * 替换脚本中的表达式类型变量
     *
     * @param sql       原始SQL
     * @param variables 变量
     * @return 替换后的SQL
     */
    public static String replaceFragmentVariables(String sql, List<ScriptVariable> variables) {
        if (CollectionUtils.isEmpty(variables)) {
            return sql;
        }
        for (ScriptVariable variable : variables) {
            if (ValueType.FRAGMENT.equals(variable.getValueType())) {
                int size = Iterables.size(variable.getValues());
                if (size != 1) {
                    throw new RuntimeException("参数个数不正确");
                }
                sql = sql.replace(variable.getNameWithQuote(), Iterables.get(variable.getValues(), 0));
            }
        }
        return sql;
    }

    /**
     * 移除SQL末尾的分号
     *
     * @param sql 原始SQL
     * @return 移除末尾分号的SQL
     */
    public static String removeEndDelimiter(String sql) {
        if (StringUtils.isBlank(sql)) {
            return sql;
        }
        sql = sql.trim();
        sql = StringUtils.removeEnd(sql, SqlSplitter.DEFAULT_DELIMITER + "");
        sql = sql.trim();
        if (sql.endsWith(SqlSplitter.DEFAULT_DELIMITER + "")) {
            return removeEndDelimiter(sql);
        } else {
            return sql;
        }
    }

    public static String cleanupSql(String sql) {
        //sql = sql.replaceAll(REG_SQL_SINGLE_LINE_COMMENT, " ");
        //sql = sql.replaceAll(REG_SQL_MULTI_LINE_COMMENT, " ");
        sql = sql.replace(CharUtils.CR, CharUtils.toChar(" "));
        sql = sql.replace(CharUtils.LF, CharUtils.toChar(" "));
        return sql.trim();
    }

    public static String cleanupSqlComments(String sql, SqlDialect sqlDialect) {
        Quoting quoting = Lex.MYSQL.quoting;
        if (sqlDialect != null) {
            quoting = sqlDialect.configureParser(SqlParser.Config.DEFAULT).quoting();
        }
        List<SqlParserPos> posList = new ArrayList<>();

        SqlSimpleParser.Tokenizer tokenizer = new SqlSimpleParser.Tokenizer(sql, "", quoting);
        int currPos = 0;
        while (true) {
            SqlSimpleParser.Token token = tokenizer.nextToken();
            if (token == null) {
                break;
            } else {
                Object tokenType = ReflectUtils.getFieldValue(token, "type");
                Integer endIndex =  ReflectUtils.getFieldValue(tokenizer, "pos");
                if (tokenType.toString().equals(TokenType.COMMENT.name())) {
                    posList.add(new SqlParserPos(0, currPos, 0, endIndex));
                }
                currPos = endIndex;
            }
        }
        int removeLength = 0;
        for (SqlParserPos pos : posList) {
            String pattern = sql.substring(pos.getColumnNum() - removeLength, pos.getEndColumnNum() - removeLength);
            sql = StringUtils.replaceOnce(sql, pattern, "");
            removeLength = removeLength + pattern.length();
        }
        return sql.trim();
    }

    /**
     * 处理sql with语句
     *
     * @param sql
     * @return
     */
    public static String rebuildSqlWithFragment(String sql) {
        if (!sql.toLowerCase().startsWith("with")) {
            Matcher matcher = Pattern.compile(REG_WITH_SQL_FRAGMENT).matcher(sql);
            if (matcher.find()) {
                String withFragment = matcher.group();
                if (!StringUtils.isEmpty(withFragment)) {
                    if (withFragment.length() > 6) {
                        int lastSelectIndex = withFragment.length() - 6;
                        sql = sql.replace(withFragment, withFragment.substring(lastSelectIndex));
                        withFragment = withFragment.substring(0, lastSelectIndex);
                    }
                    String space = " ";
                    sql = withFragment + space + sql;
                    sql = sql.replaceAll(space + "{2,}", space);
                }
            }
        }
        return sql;
    }

    public static char[] findMissedParentheses(String str) {
        Stack<Integer> stack = new Stack<>();
        Stack<Integer> toRemove = new Stack<>();
        for (int i = 0; i < str.length(); i++) {
            char chr = str.charAt(i);
            if ('(' == chr) {
                stack.push(i);
            } else if (')' == chr) {
                if (stack.isEmpty()) {
                    toRemove.push(i);
                } else {
                    stack.pop();
                }
            }
        }
        while (!stack.isEmpty()) {
            toRemove.add(stack.pop());
        }
        if (toRemove.isEmpty()) {
            return new char[0];
        }
        char[] missedParentheses = new char[toRemove.size()];
        for (int i = 0; i < toRemove.size(); i++) {
            char c = str.charAt(toRemove.get(i));
            if (c == '(') {
                missedParentheses[i] = ')';
            } else {
                missedParentheses[i] = '(';
            }
        }
        return missedParentheses;
    }

    //去除字段别名中的表名
    public static String cleanupTableCloumnAlias(String queryScriptSQL) {
        if(StringUtils.isBlank(queryScriptSQL)){
            return "";
        }
        queryScriptSQL = queryScriptSQL.replaceAll("`\\w+\\.", "`");
        return queryScriptSQL;
    }

    public static void main(String[] args) {
        String queryScriptSQL = "SELECT `test_data`.`压气机排气温度` AS `test_data.压气机排气温度`, `test_data`.`TCA冷却器进口给水压力` AS `test_data.TCA冷却器进口给水压力`, `test_data`.`时间` AS `test_data.时间`, `test_data`.`TCA冷却器进口给水温度` AS `test_data.TCA冷却器进口给水温度`, `test_data`.`转子冷却空气温度均值` AS `test_data.转子冷却空气温度均值`, `test_data`.`TCA进口冷却水流量` AS `test_data.TCA进口冷却水流量`, `test_data`.`TCA出口给水压力` AS `test_data.TCA出口给水压力`, `test_data`.`燃机转速` AS `test_data.燃机转速`, `test_data`.`燃机负荷` AS `test_data.燃机负荷`, `test_data`.`TCA出口给水温度` AS `test_data.TCA出口给水温度`  FROM `test_data`";
        queryScriptSQL = cleanupTableCloumnAlias(queryScriptSQL);
        System.out.println(queryScriptSQL);
    }
}
