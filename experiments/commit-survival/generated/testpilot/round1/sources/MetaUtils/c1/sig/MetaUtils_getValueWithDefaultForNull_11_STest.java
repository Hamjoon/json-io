package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForNull_11_STest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Arrange: a map with a present non‑null value, a present null value, and no entry for a third key
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        map.put("nullValue", null);
        Integer defaultValue = 99;

        // Act & Assert
        // 1. Existing key with non‑null value returns the map value
        Integer resultPresent = MetaUtils.getValueWithDefaultForNull(map, "present", defaultValue);
        assertEquals("Should return the existing non‑null value", Integer.valueOf(42), resultPresent);

        // 2. Existing key with null value returns the default
        Integer resultNull = MetaUtils.getValueWithDefaultForNull(map, "nullValue", defaultValue);
        assertEquals("Should return the default when map value is null", defaultValue, resultNull);

        // 3. Missing key returns the default
        Integer resultMissing = MetaUtils.getValueWithDefaultForNull(map, "missing", defaultValue);
        assertEquals("Should return the default when key is absent", defaultValue, resultMissing);
    }
}
