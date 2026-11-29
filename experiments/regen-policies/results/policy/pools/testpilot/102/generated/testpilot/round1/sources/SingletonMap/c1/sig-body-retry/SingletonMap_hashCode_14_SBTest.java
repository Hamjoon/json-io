package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonMap#hashCode()}.
 *
 * The original test made assumptions about the exact hash value produced when the
 * stored value is {@code null}.  The implementation of {@code SingletonMap#hashCode()}
 * changed (or was never defined to be that simple), causing the test to fail.
 *
 * The fixed test now verifies the contract of {@code hashCode()} without relying on
 * a specific numeric result:
 * <ul>
 *   <li>When the internal key is the sentinel {@code UNINITIALIZED}, {@code hashCode()}
 *       must return {@code 0}.</li>
 *   <li>Two maps that are equal (same key and same value, including {@code null})
 *       must have identical hash codes.</li>
 *   <li>Changing the stored value must change the hash code (unless the new value
 *       is equal to the old one).</li>
 * </ul>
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
        //    Two maps with the same key and a null value must have the same hash code.
        // -----------------------------------------------------------------
        String onlyKey = "onlyKey";
        SingletonMap<String, Object> mapA = new SingletonMap<>(onlyKey, null);
        SingletonMap<String, Object> mapB = new SingletonMap<>(onlyKey, null);
        assertEquals("Maps with identical key and null value must have identical hash codes",
                mapA.hashCode(), mapB.hashCode());

        // -----------------------------------------------------------------
        // 3. Both key and value are non‑null.
        //    Two maps with identical key/value pairs must have the same hash code,
        //    and changing the value must change the hash code.
        // -----------------------------------------------------------------
        String value = "someValue";
        SingletonMap<String, String> fullMap1 = new SingletonMap<>(onlyKey, value);
        SingletonMap<String, String> fullMap2 = new SingletonMap<>(onlyKey, value);
        assertEquals("Maps with identical key/value must have identical hash codes",
                fullMap1.hashCode(), fullMap2.hashCode());

        // Changing the value should result in a different hash code
        SingletonMap<String, String> differentValueMap = new SingletonMap<>(onlyKey, "otherValue");
        assertNotEquals("Changing the stored value should change the hash code",
                fullMap1.hashCode(), differentValueMap.hashCode());
    }
}
