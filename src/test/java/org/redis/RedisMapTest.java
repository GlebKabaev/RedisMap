package org.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import redis.clients.jedis.Jedis;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class RedisMapTest {

    @Mock
    private Jedis jedisMock;

    private RedisMap redisMap;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        redisMap = new RedisMap(jedisMock);
    }

    @Test
    void testPing() {
        when(jedisMock.ping()).thenReturn("PONG");
        assertEquals("PONG", redisMap.ping());
    }

    @Test
    void testSize() {
        when(jedisMock.dbSize()).thenReturn(0L);
        assertEquals(0, redisMap.size());

        when(jedisMock.dbSize()).thenReturn(3L);
        assertEquals(3, redisMap.size());
    }

    @Test
    void testIsEmpty() {
        when(jedisMock.dbSize()).thenReturn(0L);
        assertTrue(redisMap.isEmpty());

        when(jedisMock.dbSize()).thenReturn(1L);
        assertFalse(redisMap.isEmpty());
    }

    @Test
    void testContainsKey() {
        when(jedisMock.exists("existingKey")).thenReturn(true);
        when(jedisMock.exists("missingKey")).thenReturn(false);

        assertTrue(redisMap.containsKey("existingKey"));
        assertFalse(redisMap.containsKey("missingKey"));
    }

    @Test
    void testContainsValue() {
        Set<String> keys = new HashSet<>(Arrays.asList("key1", "key2", "key3"));
        when(jedisMock.keys("*")).thenReturn(keys);
        when(jedisMock.get("key1")).thenReturn("value1");
        when(jedisMock.get("key2")).thenReturn("value2");
        when(jedisMock.get("key3")).thenReturn("value3");

        assertTrue(redisMap.containsValue("value2"));
        assertFalse(redisMap.containsValue("missingValue"));
    }

    @Test
    void testGet() {
        when(jedisMock.get("key")).thenReturn("value");
        assertEquals("value", redisMap.get("key"));

        when(jedisMock.get("missingKey")).thenReturn(null);
        assertNull(redisMap.get("missingKey"));
    }

    @Test
    void testPut_NewKey() {
        when(jedisMock.get("newKey")).thenReturn(null);
        when(jedisMock.set("newKey", "newValue")).thenReturn("OK");

        assertNull(redisMap.put("newKey", "newValue"));
        verify(jedisMock).set("newKey", "newValue");
    }

    @Test
    void testPut_ExistingKey() {
        when(jedisMock.get("existingKey")).thenReturn("oldValue");
        when(jedisMock.set("existingKey", "newValue")).thenReturn("OK");

        assertEquals("oldValue", redisMap.put("existingKey", "newValue"));
        verify(jedisMock).set("existingKey", "newValue");
    }

    @Test
    void testRemove() {
        when(jedisMock.get("keyToRemove")).thenReturn("value");
        when(jedisMock.del("keyToRemove")).thenReturn(1L);

        assertEquals("value", redisMap.remove("keyToRemove"));
        verify(jedisMock).del("keyToRemove");

        when(jedisMock.get("missingKey")).thenReturn(null);
        when(jedisMock.del("missingKey")).thenReturn(0L);
        assertNull(redisMap.remove("missingKey"));
    }

    @Test
    void testPutAll() {
        Map<String, String> inputMap = new HashMap<>();
        inputMap.put("key1", "value1");
        inputMap.put("key2", "value2");

        when(jedisMock.get("key1")).thenReturn(null);
        when(jedisMock.get("key2")).thenReturn(null);
        when(jedisMock.set(anyString(), anyString())).thenReturn("OK");

        redisMap.putAll(inputMap);

        verify(jedisMock).set("key1", "value1");
        verify(jedisMock).set("key2", "value2");
    }

    @Test
    void testClear() {
        when(jedisMock.flushDB()).thenReturn("OK");
        redisMap.clear();
        verify(jedisMock).flushDB();
    }

    @Test
    void testKeySet() {
        Set<String> expectedKeys = new HashSet<>(Arrays.asList("key1", "key2"));
        when(jedisMock.keys("*")).thenReturn(expectedKeys);

        Set<String> actualKeys = redisMap.keySet();
        assertEquals(expectedKeys, actualKeys);
    }

    @Test
    void testValues() {
        Set<String> keys = new HashSet<>(Arrays.asList("key1", "key2"));
        when(jedisMock.keys("*")).thenReturn(keys);
        when(jedisMock.get("key1")).thenReturn("value1");
        when(jedisMock.get("key2")).thenReturn("value2");

        Collection<String> actualValues = redisMap.values();
        assertEquals(2, actualValues.size());
        assertTrue(actualValues.contains("value1"));
        assertTrue(actualValues.contains("value2"));
    }

    @Test
    void testEntrySet() {
        Set<String> keys = new HashSet<>(Arrays.asList("key1", "key2"));
        when(jedisMock.keys("*")).thenReturn(keys);
        when(jedisMock.get("key1")).thenReturn("value1");
        when(jedisMock.get("key2")).thenReturn("value2");

        Set<Map.Entry<String, String>> actualEntries = redisMap.entrySet();
        assertEquals(2, actualEntries.size());

        Map<String, String> entryMap = new HashMap<>();
        for (Map.Entry<String, String> entry : actualEntries) {
            entryMap.put(entry.getKey(), entry.getValue());
        }
        assertEquals("value1", entryMap.get("key1"));
        assertEquals("value2", entryMap.get("key2"));
    }
}