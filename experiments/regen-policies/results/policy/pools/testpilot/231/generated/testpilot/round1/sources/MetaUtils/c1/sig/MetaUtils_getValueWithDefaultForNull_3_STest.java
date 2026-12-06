package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#getValueWithDefaultForNull(Map, Object, Object)}.
 * The single test method exercises all relevant branches:
 * <ul>
 *   <li>Map is {@code null}</li>
 *   <li>Map does not contain the key</li>
 *   <li>Map contains the key with a non‑null value</li>
 *   <li>Map contains the key with a {@code null} value</li>
 * </ul>
 */
public class MetaUtils_getValueWithDefaultForNull_3_STest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Default value to be used when the map is null, the key is missing, or the stored value is null
        Integer defaultValue = 99;

        // 1. Map is null
        assertEquals("When map is null the default should be returned",
                defaultValue,
                MetaUtils.getValueWithDefaultForNull(null, "anyKey", defaultValue));

        // Prepare a non‑null map with various entries
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);   // non‑null value
        map.put("nullVal", null); // explicit null value

        // 2. Key present with non‑null value
        assertEquals("Should return the actual value when present and non‑null",
                Integer.valueOf(42),
                MetaUtils.getValueWithDefaultForNull(map, "present", defaultValue));

        // 3. Key present but value is null
        assertEquals("Should return the default when the stored value is null",
                defaultValue,
                MetaUtils.getValueWithDefaultForNull(map, "nullVal", defaultValue));

        // 4. Key absent from the map
        assertEquals("Should return the default when the key is absent",
                defaultValue,
                MetaUtils.getValueWithDefaultForNull(map, "missing", defaultValue));
    }
}
