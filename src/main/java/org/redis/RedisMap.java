package org.redis;

import redis.clients.jedis.Jedis;

import java.util.*;

public class RedisMap implements Map<String, String> {

    private final Jedis jedis;

    public RedisMap(Jedis jedis) {
        this.jedis = jedis;
    }

    public String ping() {
        return jedis.ping();
    }

    @Override
    public int size() {
        return Math.toIntExact(jedis.dbSize());
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return jedis.exists(key.toString());
    }

    @Override
    public boolean containsValue(Object value) {
      return values().contains(value);
    }

    @Override
    public String get(Object key) {
        return jedis.get(key.toString());
    }

    @Override
    public String put(String key, String value) {
        String prev = get(key);
        jedis.set(key, value);
        return prev;
    }

    @Override
    public String remove(Object key) {
        String prev = get(key);
        jedis.del(key.toString());
        return prev;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public void clear() {
        jedis.flushDB();
    }

    @Override
    public Set<String> keySet() {
        return jedis.keys("*");
    }

    @Override
    public Collection<String> values() {
        Set<String> keys = keySet();
        List<String> vals = new ArrayList<>(keys.size());
        for (String key : keys) {
            vals.add(get(key));
        }
        return vals;
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        Set<String> keys = keySet();
        Set<Entry<String, String>> entries = new HashSet<>(keys.size());
        for (String key : keys) {
            entries.add(new AbstractMap.SimpleEntry<>(key, get(key)));
        }
        return entries;
    }
}
