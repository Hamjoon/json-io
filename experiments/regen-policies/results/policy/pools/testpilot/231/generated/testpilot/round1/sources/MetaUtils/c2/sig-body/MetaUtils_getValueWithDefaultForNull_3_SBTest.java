package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForNull_3_SBTest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Arrange
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 10);   // non‑null value
        map.put("nullVal", null); // explicit null entry
        Integer defaultValue = 99;

        // Act & Assert
        // 1. Key present with non‑null value → returns the stored value
        Integer resultPresent = MetaUtils.getValueWithDefaultForNull(map, "present", defaultValue);
        assertEquals("Should return the existing non‑null value", Integer.valueOf(10), resultPresent);

        // 2. Key present with null value → returns the default
        Integer resultNullVal = MetaUtils.getValueWithDefaultForNull(map, "nullVal", defaultValue);
        assertEquals("Should return the default when map value is null", defaultValue, resultNullVal);

        // 3. Key absent from map → returns the default
        Integer resultMissing = MetaUtils.getValueWithDefaultForNull(map, "missing", defaultValue);
        assertEquals("Should return the default when key is missing", defaultValue, resultMissing);
    }
}
