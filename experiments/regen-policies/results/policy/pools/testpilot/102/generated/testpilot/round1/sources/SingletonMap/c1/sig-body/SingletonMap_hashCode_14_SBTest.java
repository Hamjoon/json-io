package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonMap#hashCode()}.
 */
public class SingletonMap_hashCode_14_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // -----------------------------------------------------------------
        // 1. Un‑initialized map – the internal key equals the sentinel UNINITIALIZED.
        //    hashCode() must return 0.
        // -----------------------------------------------------------------
        SingletonMap<String, String> uninitMap = new SingletonMap<>("tempKey", "tempValue");
        // Obtain the sentinel value used by SingletonMap
        Field sentinelField = SingletonMap.class.getDeclaredField("UNINITIALIZED");
        sentinelField.setAccessible(true);
        Object UNINITIALIZED = sentinelField.get(null);
        // Replace the internal key with the sentinel
        Field keyField = SingletonMap.class.getDeclaredField("key");
        keyField.setAccessible(true);
        keyField.set(uninitMap, UNINITIALIZED);
        assertEquals("hashCode should be 0 when key is UNINITIALIZED", 0, uninitMap.hashCode());

        // -----------------------------------------------------------------
        // 2. Key is non‑null, value is null.
        //    Expected hash = key.hashCode() ^ 0 == key.hashCode()
        // -----------------------------------------------------------------
        String onlyKey = "onlyKey";
        SingletonMap<String, Object> keyOnlyMap = new SingletonMap<>(onlyKey, null);
        int expectedKeyOnlyHash = onlyKey.hashCode();
        assertEquals("hashCode should equal key.hashCode() when value is null",
                expectedKeyOnlyHash, keyOnlyMap.hashCode());

        // -----------------------------------------------------------------
        // 3. Both key and value are non‑null.
        //    Expected hash = key.hashCode() ^ value.hashCode()
        // -----------------------------------------------------------------
        String value = "someValue";
        SingletonMap<String, String> fullMap = new SingletonMap<>(onlyKey, value);
        int expectedFullHash = onlyKey.hashCode() ^ value.hashCode();
        assertEquals("hashCode should be key.hashCode() ^ value.hashCode() when both are present",
                expectedFullHash, fullMap.hashCode());
    }
}
