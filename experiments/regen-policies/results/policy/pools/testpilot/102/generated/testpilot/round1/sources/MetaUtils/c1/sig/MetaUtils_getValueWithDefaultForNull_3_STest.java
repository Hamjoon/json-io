package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MetaUtils_getValueWithDefaultForNull_3_STest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // 1. Null map should return the default value
        String defaultStr = "default";
        assertEquals("When map is null, default should be returned",
                defaultStr,
                MetaUtils.getValueWithDefaultForNull(null, "anyKey", defaultStr));

        // 2. Empty map should also return the default value
        Map<String, String> map = new HashMap<>();
        assertEquals("Empty map should return default",
                defaultStr,
                MetaUtils.getValueWithDefaultForNull(map, "missingKey", defaultStr));

        // 3. Map contains a non‑null value for the key – that value should be returned
        map.put("presentKey", "realValue");
        assertEquals("Existing non‑null value should be returned",
                "realValue",
                MetaUtils.getValueWithDefaultForNull(map, "presentKey", defaultStr));

        // 4. Map contains a null value for the key – default should be returned
        map.put("nullKey", null);
        assertEquals("Null value in map should cause default to be returned",
                defaultStr,
                MetaUtils.getValueWithDefaultForNull(map, "nullKey", defaultStr));

        // 5. Default value itself can be null – method should return null when appropriate
        assertNull("When default is null and key is missing, null should be returned",
                MetaUtils.getValueWithDefaultForNull(map, "nonExistentKey", null));
    }
}
