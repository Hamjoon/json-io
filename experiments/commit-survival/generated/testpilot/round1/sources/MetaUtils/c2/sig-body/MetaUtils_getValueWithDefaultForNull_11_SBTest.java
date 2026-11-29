package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForNull_11_SBTest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Prepare a map with a non‑null entry, a null entry and no entry for a third key
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);   // non‑null value
        map.put("nullVal", null); // explicit null value

        // 1. When the key exists and the value is non‑null, the actual value is returned
        Integer resultPresent = MetaUtils.getValueWithDefaultForNull(map, "present", 99);
        assertEquals(Integer.valueOf(42), resultPresent);

        // 2. When the key exists but the value is null, the default is returned
        Integer resultNull = MetaUtils.getValueWithDefaultForNull(map, "nullVal", 99);
        assertEquals(Integer.valueOf(99), resultNull);

        // 3. When the key does not exist in the map, the default is also returned
        Integer resultMissing = MetaUtils.getValueWithDefaultForNull(map, "missing", 99);
        assertEquals(Integer.valueOf(99), resultMissing);
    }
}
