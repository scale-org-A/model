package com.ikas.ai.common.redis.utils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import redis.clients.jedis.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * JedisUtil(推荐存Byte数组，存Json字符串效率更慢)
 * @author dbh
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "spring.redis", name = "enable", havingValue = "true", matchIfMissing = true)
public class JedisUtil {

    private static int indexdb;

    @Value("${spring.redis.database:1}")
    public void setIndexdb(int indexdb) {
        this.indexdb = indexdb;
    }

    private static JedisPool jedisPool;

    @Resource
    public void setJedisPool(JedisPool jedisPool) {
        JedisUtil.jedisPool = jedisPool;
    }

    /**
     * 获取Jedis实例
     * @param 
     * @return redis.clients.jedis.Jedis
     */
    public static synchronized Jedis getJedis() {
        try {
            if (jedisPool != null) {
                return jedisPool.getResource();
            } else {
                return null;
            }
        } catch (Exception e) {
            throw new RuntimeException("获取Jedis资源异常:" + e.getMessage());
        }
    }

    /**
     * 释放Jedis资源
     * @param
     * @return void
     */
    public static void closePool() {
        try {
            jedisPool.close();
        } catch (Exception e) {
            throw new RuntimeException("释放Jedis资源异常:" + e.getMessage());
        }
    }


    /**
     * 发布消息
     * @param channel
     * @param message
     * @return
     */
    public static Long publish(String channel, String message) {
        Long count = null;
        try(Jedis jedis = jedisPool.getResource()){
            jedis.select(indexdb);
            count = jedis.publish(channel, message);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return count;
    }

    /**
     * 订阅频道
     * @param jedisPubSub
     * @param channel
     */
    public static void subscribe(JedisPubSub jedisPubSub, String channel) {
        try(Jedis jedis = jedisPool.getResource()){
            jedis.select(indexdb);
            jedis.subscribe(jedisPubSub, channel);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }


    /**
     * 获取redis键值-object
     * @param key
     * @return java.lang.Object
     */
    public static Object getObject(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            byte[] bytes = jedis.get(key.getBytes());
            if (bytes != null && bytes.length != 0) {
                return SerializableUtil.unserializable(bytes);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("获取Redis键值getObject方法异常:key=" + key + " cause=" + e.getMessage());
        }
        return null;
    }

    /**
     * 设置redis键值-object
     * @param key
	 * @param value
     * @return java.lang.String
     */
    public static String setObject(String key, Object value) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.set(key.getBytes(), SerializableUtil.serializable(value));
        } catch (Exception e) {
            throw new RuntimeException("设置Redis键值setObject方法异常:key=" + key + " value=" + value + " cause=" + e.getMessage());
        }
    }

    /**
     * 设置redis键值-object-expiretime
     * @param key
	 * @param value
	 * @param expiretime 单位秒
     * @return java.lang.String
     */
    public static String setObject(String key, Object value, int expiretime) {
        String result;
        try (Jedis jedis = jedisPool.getResource()) {
            result = jedis.set(key.getBytes(), SerializableUtil.serializable(value));
            if ("OK".equals(result)) {
                jedis.expire(key.getBytes(), expiretime);
            }
            return result;
        } catch (Exception e) {
            throw new RuntimeException("设置Redis键值setObject方法异常:key=" + key + " value=" + value + " cause=" + e.getMessage());
        }
    }

    /**
     * 获取redis键值-Json
     * @param key
     * @return java.lang.Object
     */
    public static String getJson(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.get(key);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("获取Redis键值getJson方法异常:key=" + key + " cause=" + e.getMessage());
        }
    }

    /**
     * 设置redis键值-Json
     * @param key
     * @param value
     * @return java.lang.String
     */
    public static String setJson(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.set(key, value);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("设置Redis键值setJson方法异常:key=" + key + " value=" + value + " cause=" + e.getMessage());
        }
    }

    /**
     * 设置redis键值-Json-expiretime
     * @param key
     * @param value
     * @param expiretime
     * @return java.lang.String
     */
    public static String setJson(String key, String value, int expiretime) {
        String result;
        try (Jedis jedis = jedisPool.getResource()) {
            result = jedis.set(key, value);
            if ("OK".equals(result)) {
                jedis.expire(key, expiretime);
            }
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("设置Redis键值setJson方法异常:key=" + key + " value=" + value + " cause=" + e.getMessage());
        }
    }

    /**
     * 删除key
     * @param key
     * @return java.lang.Long
     */
    public static Long delKey(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.del(key.getBytes());
        } catch (Exception e) {
            throw new RuntimeException("删除Redis的键delKey方法异常:key=" + key + " cause=" + e.getMessage());
        }
    }

    /**
     * 删除key,注意此处删除的key，其对应的值存储的是字符串而不是bytes
     * @param key
     * @return java.lang.Long
     */
    public static Long delKeyStr(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.del(key);
        } catch (Exception e) {
            throw new RuntimeException("删除Redis的键delKey方法异常:key=" + key + " cause=" + e.getMessage());
        }
    }

    /**
     * 通配符删除key
     * @param keys
     */
    public static void scanDelKey(String keys) {
        try (Jedis jedis = jedisPool.getResource()) {
            ScanParams scanParams = new ScanParams();
            // 设置每次scan个数
            scanParams.count(100);
            scanParams.match("*"+keys+"*");
            String cursor = "0";
            do{
                ScanResult<String> result = jedis.scan(cursor,scanParams);
                List<String> list = result.getResult();
                if(!CollectionUtils.isEmpty(list)){
                    list.forEach(item -> {
                        delKey(item);
                    });
                }
                cursor = result.getCursor();
            } while (!cursor.equals("0"));
        } catch (Exception e) {
            throw new RuntimeException("删除Redis的键方法异常:key=" + keys + " cause=" + e.getMessage());
        }
    }

    /**
     * key是否存在
     * @param key
     * @return java.lang.Boolean
     */
    public static Boolean exists(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.exists(key.getBytes());
        } catch (Exception e) {
            throw new RuntimeException("查询Redis的键是否存在exists方法异常:key=" + key + " cause=" + e.getMessage());
        }
    }

    /**
     * 模糊查询获取key集合(keys的速度非常快，但在一个大的数据库中使用它仍然可能造成性能问题，生产不推荐使用)
     * @param key
     * @return java.util.Set<java.lang.String>
     */
    public static Set<String> keysS(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.keys(key);
        } catch (Exception e) {
            throw new RuntimeException("模糊查询Redis的键集合keysS方法异常:key=" + key + " cause=" + e.getMessage());
        }
    }

    /**
     * 模糊查询获取key集合(keys的速度非常快，但在一个大的数据库中使用它仍然可能造成性能问题，生产不推荐使用)
     * @param key
     * @return java.util.Set<java.lang.String>
     */
    public static Set<byte[]> keysB(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.keys(key.getBytes());
        } catch (Exception e) {
            throw new RuntimeException("模糊查询Redis的键集合keysB方法异常:key=" + key + " cause=" + e.getMessage());
        }
    }

    /**
     * 获取过期剩余时间
     * @param key
     * @return java.lang.String
     */
    public static Long ttl(String key) {
        Long result = -2L;
        try (Jedis jedis = jedisPool.getResource()) {
            result = jedis.ttl(key);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("获取Redis键过期剩余时间ttl方法异常:key=" + key + " cause=" + e.getMessage());
        }
    }

    /**
     * 获取过期剩余时间
     * @param key
     * @return java.lang.String
     */
    public static Long incr(String key) {
        Long result;
        try (Jedis jedis = jedisPool.getResource()) {
            result = jedis.incr(key);
            return result;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * 获取string字符串值
     * @param key
     * @return
     */
    public static String getKey(String key) {
        try (Jedis jedis = jedisPool.getResource()) {
            String value = jedis.get(key);
            return value;
        } catch (Exception e) {
            throw new RuntimeException("获取Redis键值getObject方法异常:key=" + key + " cause=" + e.getMessage());
        }
    }


    /**
     * <p>
     * 通过key向list尾部添加字符串
     * </p>
     *
     * @param key
     * @param strs
     *            可以使一个string 也可以使string数组
     * @return 返回list的value个数
     */
    public static Long rpush(String key, String... strs) {
        Long res = null;
        try (Jedis jedis = jedisPool.getResource()) {
            res = jedis.rpush(key, strs);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        return res;
    }

    /**
     * 获取key当前页的list
     * @param key
     * @param
     * @param pageSize
     * @return
     */
    public static List<String> page(String key, int pageNum, int pageSize){
        String res = null;
        List<String> lrange = null;
        try (Jedis jedis = jedisPool.getResource()) {
            lrange = jedis.lrange(key, (pageNum - 1) * pageSize, pageNum * pageSize);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        return lrange;
    }

    /**
     * 查询所有数据列表
     * @param key
     * @param start
     * @param end
     * @return
     */
    public static List<String> selectAll(String key, int start, int end){
        String res = null;
        List<String> lrange = null;
        try (Jedis jedis = jedisPool.getResource()) {
            lrange = jedis.lrange(key, start, end);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        return lrange;
    }

    /**
     * 获取key的总条数
     * @param key
     * @return
     */
    public static long count(String key){
        long total = 0L;
        try (Jedis jedis = jedisPool.getResource()) {
            total = jedis.llen(key);
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        return total;
    }

}
