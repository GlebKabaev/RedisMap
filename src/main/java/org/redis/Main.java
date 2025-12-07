package org.redis;

import redis.clients.jedis.Jedis;


public class Main {
    public static void main(String[] args) {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            RedisMap redisMap = new RedisMap(jedis);

        }
    }
}