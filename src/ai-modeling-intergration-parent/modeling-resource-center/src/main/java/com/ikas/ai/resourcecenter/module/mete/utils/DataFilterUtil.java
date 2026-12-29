package com.ikas.ai.resourcecenter.module.mete.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.nacos.common.utils.Objects;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.mete.model.Mete;
import com.ikas.ai.resourcecenter.module.mete.model.dto.DataPointDataQueryDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointDataVO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.DataPointsDataVO;
import com.ikas.ai.resourcecenter.utils.ConstUtil;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @desc: 数据过滤工具
 * @author: wx
 * @date: 2023/8/2 17:43
 * @version: V1.0
 */
public class DataFilterUtil {
    private static final Pattern DATE_TIME_PATTERN1 = Pattern.compile("\\d{4}-\\d{1,2}-\\d{1,2} \\d{2}:\\d{2}:\\d{2}");
    private static final Pattern DATE_TIME_PATTERN2 = Pattern.compile("\\d{4}/\\d{2}/\\d{2} \\d{2}:\\d{2}:\\d{2}");
    private static final Pattern INTEGER_PATTERN = Pattern.compile("^[1-9][0-9]*$");

    public static void filterData(DataPointDataVO vo, DataPointDataQueryDTO dto, List<List<Object>> items, int pageSize) {
        Map<Object, Object> map = new HashMap<>();
        for (List<Object> item : items) {
            map.put(item.get(0), item.get(1));
        }
        vo.setResult(map);
    }

    public static void filterData(DataPointsDataVO vo, DataPointDataQueryDTO dto, List<List<Object>> items, int pageSize) {
        List<List<Object>> data = new ArrayList<>();
        boolean done = filterData(dto, items, (t, item) -> {
            item.set(0, object2TimeString(t));
            data.add(item);
        });
        if (done) {
            vo.setItems(data);
        } else {
            vo.setItems(items);
        }
        if (items.size() < pageSize) {
            vo.setOffset(-1);
        } else {
            vo.setOffset(dto.getOffset() + pageSize);
        }
    }

    public static boolean filterData(DataPointDataQueryDTO dto, List<List<Object>> items, BiConsumer<LocalDateTime, List<Object>> consumer) {
        Integer interval = dto.getInterval();
        if (interval != null && interval > 0) {
            int second = interval;
            Timestamp t = object2TimeStamp(items.get(0).get(0));
            Duration duration = Duration.between(dto.getStartTime(), t.toLocalDateTime());

            int ceil = (int) Math.ceil((double) duration.getSeconds() / second);
            LocalDateTime startTime = dto.getStartTime().plusSeconds((long) second * ceil);
            DataFilterUtil.filterByIntervals(items, startTime, second, consumer);
            return true;
        } else if (dto.getGranularity() != null && dto.getGranularity() > 0 && dto.getGranularity() < 1) {
            DataFilterUtil.filterByGranularity(dto.getOffset(), items.size(), dto.getGranularity(), i -> {
                List<Object> item = items.get(i);
                Timestamp t = object2TimeStamp(item.get(0));
                consumer.accept(t.toLocalDateTime(), item);
            });
            return true;
        }
        return false;
    }

    /**
     * 根据时间增量对数据进行过滤
     * 采用策略：取大于分隔时间的第一个值
     *
     * @param items
     * @param nextTime 第一个需要过滤的时间
     * @param interval 时间间隔（秒）
     * @param consumer
     */
    public static void filterByIntervals(List<List<Object>> items, LocalDateTime nextTime, int interval, BiConsumer<LocalDateTime, List<Object>> consumer) {
        if (CollUtil.isEmpty(items)) return;
        for (int i = 0; i < items.size(); i++) {
            List<Object> item = items.get(i);
            Timestamp t = object2TimeStamp(item.get(0));
            LocalDateTime time = t.toLocalDateTime();
            if (!time.isBefore(nextTime)) {
                consumer.accept(nextTime, item);
                nextTime = nextTime.plusSeconds(interval);
            }
        }
    }

    /**
     * 根据颗粒度过滤
     *
     * @param offset      当前批次偏移量
     * @param size        当前批次数据量
     * @param granularity 颗粒度
     * @param consumer
     */
    public static void filterByGranularity(long offset, long size, float granularity, Consumer<Integer> consumer) {
        if (granularity > 1) throw new BusinessException("过滤用的颗粒度大小不能大于1，传入值：" + granularity);
        float stepSize = 1 / (1 - granularity);
        float nextOffset = offset + stepSize - 1;
        long s = offset + size;
        for (long i = offset; i < s; i++) {
            if (i >= nextOffset) {
                nextOffset += stepSize;
                continue;
            }
            consumer.accept((int) (i - offset));
        }
    }

    public static Float getHVal(Mete mete) {
        Float val = null;
        if (StrUtil.isNotBlank(mete.getValueH())) {
            try {
                val = Float.parseFloat(mete.getValueH());
            } catch (Exception e) {
            }
        }
        if (val == null && StrUtil.isNotBlank(mete.getValueHH())) {
            try {
                val = Float.parseFloat(mete.getValueHH());
            } catch (Exception e) {
            }
        }
        return val;
    }

    public static Float getLVal(Mete mete) {
        Float val = null;
        if (StrUtil.isNotBlank(mete.getValueL())) {
            try {
                val = Float.parseFloat(mete.getValueL());
            } catch (Exception e) {
            }
        }
        if (val == null && StrUtil.isNotBlank(mete.getValueLL())) {
            try {
                val = Float.parseFloat(mete.getValueLL());
            } catch (Exception e) {
            }
        }
        return val;
    }

    public static String timestamp2String(Timestamp ts) {
        LocalDateTime localDateTime = ts.toLocalDateTime();
        return localDateTime.format(ConstUtil.DATE_TIME_FORMATTER);
    }

    public static Timestamp object2TimeStamp(Object o) {
        if (o instanceof Timestamp) {
            return (Timestamp) o;
        } else if (o instanceof Number) {
            Number n = (Number) o;
            return new Timestamp(n.longValue());
        } else if (o instanceof String) {
            String s = (String) o;
            Matcher matcher = INTEGER_PATTERN.matcher(s);
            if (matcher.matches()) {
                return new Timestamp(Long.parseLong(s));
            }
            matcher = DATE_TIME_PATTERN1.matcher(s);
            if (matcher.matches()) {
                return Timestamp.valueOf(s);
            }
            matcher = DATE_TIME_PATTERN2.matcher(s);
            if (matcher.matches()) {
                return Timestamp.valueOf(LocalDateTime.from(ConstUtil.DATE_TIME_FORMATTER2.parse(s)));
            }
        }
        return null;
    }

    public static String object2TimeString(Object o) {
        if (o instanceof LocalDateTime) {
            return ((LocalDateTime) o).format(ConstUtil.DATE_TIME_FORMATTER);
        } else if (o instanceof Timestamp) {
            return timestamp2String((Timestamp) o);
        } else if (o instanceof Number) {
            Number n = (Number) o;
            return DateUtil.formatDateTime(DateUtil.date(n.longValue()));
        }
        return Objects.toString(o);
    }

    public static double object2Double(Object o) {
        double v;
        if (o instanceof String) {
            v = Double.parseDouble((String) o);
        } else {
            Number n = (Number) o;
            v = n.doubleValue();
        }
        return v;
    }

//    public static void main(String[] args) {
//        long offset = 999;
//        int pageSize = 500;
//        int pageNum = (int) Math.ceil(offset / pageSize) + 1;
//        System.out.println(pageNum);
//    }

}
