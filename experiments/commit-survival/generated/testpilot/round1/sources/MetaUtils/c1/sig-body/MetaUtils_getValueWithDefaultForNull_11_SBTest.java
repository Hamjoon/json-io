package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForNull_11_SBTest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Arrange: create a map with a null value and a non‑null value
        Map<String, String> map = new HashMap<>();
        map.put("present", "value");
        map.put("nullValue", null);
        // Note: we do NOT put a key "missing" to simulate absent key

        // Act & Assert: when the key is present and non‑null, the actual value is returned
        String resultPresent = MetaUtils.getValueWithDefaultForNull(map, "present", "default");
        assertEquals("value", resultPresent);

        // Act & Assert: when the key is present but maps to null, the default is returned
        String resultNull = MetaUtils.getValueWithDefaultForNull(map, "nullValue", "default");
        assertEquals("default", resultNull);

        // Act & Assert: when the key is missing, map.get returns null, so default is returned
        String resultMissing = MetaUtils.getValueWithDefaultForNull(map, "missing", "default");
        assertEquals("default", resultMissing);
    }
}
