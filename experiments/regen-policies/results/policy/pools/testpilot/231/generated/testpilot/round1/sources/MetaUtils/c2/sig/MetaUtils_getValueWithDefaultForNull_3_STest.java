package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MetaUtils_getValueWithDefaultForNull_3_STest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Prepare a map with a present non‑null value, a present null value, and no entry for a key.
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        map.put("nullValue", null);

        // 1. Key exists and value is non‑null → should return the actual value.
        Integer resultPresent = MetaUtils.getValueWithDefaultForNull(map, "present", 99);
        assertEquals(Integer.valueOf(42), resultPresent);

        // 2. Key exists but value is null → should return the supplied default.
        Integer resultNull = MetaUtils.getValueWithDefaultForNull(map, "nullValue", 99);
        assertEquals(Integer.valueOf(99), resultNull);

        // 3. Key does not exist → should also return the supplied default.
        Integer resultMissing = MetaUtils.getValueWithDefaultForNull(map, "missing", 99);
        assertEquals(Integer.valueOf(99), resultMissing);
    }
}
