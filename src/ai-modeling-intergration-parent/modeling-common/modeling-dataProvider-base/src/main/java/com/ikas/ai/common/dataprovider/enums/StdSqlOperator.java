package com.ikas.ai.common.dataprovider.enums;

import java.util.concurrent.ConcurrentHashMap;

public enum StdSqlOperator {

    //aggregators
    SUM("SUM"),
    AVG("AVG"),
    MAX("MAX"),
    MIN("MIN"),
    COUNT("COUNT"),
    DISTINCT("DISTINCT"),
    VAR("VAR"),
    STDDEV("STDDEV"),
    MEDIAN("MEDIAN"),
//    PERCENTILE("PERCENTILE"),
    //获得 expr1 的指数为 expr2 的幂。 TDengine
    POW("POW"),
    //TDengine
    HISTOGRAM("HISTOGRAM"),
    PERCENTILE("PERCENTILE"),
    //TDengine
    APERCENTILE("APERCENTILE"),
    //TDengine
    ELAPSED("ELAPSED"),
    //TDengine
    LEASTSQUARES("LEASTSQUARES"),
    //TDengine
    SPREAD("SPREAD"),
    //TDengine
    HYPERLOGLOG("HYPERLOGLOG"),

    // math
    ABS("ABS"),
    CEIL("CEIL"),
    CEILING("CEILING"),
    FLOOR("FLOOR"),
    POWER("POWER"),
    ROUND("ROUND"),
    SQRT("SQRT"),
    EXP("EXP"),
    //获得 expr1 对于底数 expr2 的对数。如果 expr2 参数省略，则返回指定字段的自然对数值。 TDengine
    LOG("LOG"),
    LOG10("LOG10"),
    LN("LN"),
    MOD("MOD"),
    RAND("RAND"),
    DEGREES("DEGREES"),
    RADIANS("RADIANS"),
    TRUNC("TRUNC"),
    SIGN("SIGN"),
    ACOS("ACOS"),
    ASIN("ASIN"),
    ATAN("ATAN"),
    ATAN2("ATAN2"),
    SIN("SIN"),
    COS("COS"),
    TAN("TAN"),
    COT("COT"),

    // strings
    //字符串长度 TDengine
    CHAR_LENGTH("CHAR_LENGTH"),
    //带分隔符的字符串连接函数。 TDengine
    CONCAT_WS("CONCAT_WS"),
    LENGTH("LENGTH"),
    CONCAT("CONCAT"),
    REPLACE("REPLACE"),
    SUBSTRING("SUBSTRING"),
    LOWER("LOWER"),
    UPPER("UPPER"),
    LTRIM("LTRIM"),
    RTRIM("RTRIM"),
    TRIM("TRIM"),
//    REGEXP_SUBSTR("REGEXP_SUBSTR"),
    //TDengine
    SUBSTR("SUBSTR"),

    // date
    NOW("NOW"),
//    TODAY("TODAY"),
    SECOND("SECOND"),
    MINUTE("MINUTE"),
    HOUR("HOUR"),
    DAY("DAY"),
    WEEK("WEEK"),
    QUARTER("QUARTER"),
    MONTH("MONTH"),
    YEAR("YEAR"),
    DAY_OF_WEEK("DAY_OF_WEEK"),
    DAY_OF_MONTH("DAY_OF_MONTH"),
    DAY_OF_YEAR("DAY_OF_YEAR"),
    //TDengine
    TIMEDIFF("TIMEDIFF"),
    //TDengine
    TIMETRUNCATE("TIMETRUNCATE"),
    //TDengine
    TIMEZONE("TIMEZONE"),

    // date aggregate
    TODAY("TODAY"),
    AGG_DATE_YEAR("AGG_DATE_YEAR"),
    AGG_DATE_QUARTER("AGG_DATE_QUARTER"),
    AGG_DATE_MONTH("AGG_DATE_MONTH"),
    AGG_DATE_WEEK("AGG_DATE_WEEK"),
    AGG_DATE_DAY("AGG_DATE_DAY"),

    //bool
    BOTTOM("BOTTOM"),
    FIRST("FIRST"),
    INTERP("INTERP"),

    LAST("LAST"),
    LAST_ROW("LAST_ROW"),

    MODE("MODE"),
    SAMPLE("SAMPLE"),
    TAIL("TAIL"),
    TOP("TOP"),
    UNIQUE("UNIQUE"),

    //TDengine时序数据库特有函数
    CSUM("CSUM"),
    DERIVATIVE("DERIVATIVE"),
    DIFF("DIFF"),
    IRATE("IRATE"),
    MAVG("MAVG"),
    STATECOUNT("STATECOUNT"),
    STATEDURATION("STATEDURATION"),
    TWA("TWA"),

    //转换函数
    CAST("CAST"),
    TO_ISO8601("TO_ISO8601"),
    TO_JSON("TO_JSON"),
    TO_UNIXTIMESTAMP("TO_UNIXTIMESTAMP"),

    DATABASE("DATABASE"),
    CLIENT_VERSION("CLIENT_VERSION"),
    SERVER_VERSION("SERVER_VERSION"),
    SERVER_STATUS("SERVER_STATUS"),

    // operator
    ADD("+"),
    SUBTRACT("/"),
    MULTIPLY("*"),
    DIVIDE("/"),
    EQUALS("="),
    NOT_EQUALS("!="),
    GREETER_THAN(">"),
    GREETER_THAN_EQ(">="),
    LESS_THAN("<"),
    LESS_THAN_EQ("<="),

    // bool
//    CONTAINS("CONTAINS"),
//    BETWEEN("BETWEEN"),

    //
    IF("IF"),
//    CASE("CASE"),
    COALESCE("COALESCE");
//    AND("AND"),
//    OR("OR"),
//    NOT("NOT");



    private final String symbol;

    StdSqlOperator(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public static StdSqlOperator symbolOf(String symbol) {
        return OPERATOR_MAP.get(symbol.toLowerCase());
    }

    private static final ConcurrentHashMap<String, StdSqlOperator> OPERATOR_MAP = new ConcurrentHashMap<>();

    static {
        for (StdSqlOperator value : values()) {
            OPERATOR_MAP.put(value.getSymbol().toLowerCase(), value);
        }
    }
}
