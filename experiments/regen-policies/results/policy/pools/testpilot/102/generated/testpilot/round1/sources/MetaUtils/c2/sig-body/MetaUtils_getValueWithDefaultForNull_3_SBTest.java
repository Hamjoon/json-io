package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MetaUtils_getValueWithDefaultForNull_3_SBTest {

    @Test
    public void testGetValueWithDefaultForNull() {
        // Arrange: create a map with a non‑null value, a null value and no entry for a third key
        Map<String, String> map = new HashMap<>();
        map.put("present", "actual");
        map.put("nullValue", null);

        // Act & Assert: key with a non‑null value returns that value
        String resultPresent = MetaUtils.getValueWithDefaultForNull(map, "present", "default");
        assertEquals("actual", resultPresent);

        // Act & Assert: key with a null value returns the supplied default
        String resultNull = MetaUtils.getValueWithDefaultForNull(map, "nullValue", "default");
        assertEquals("default", resultNull);

        // Act & Assert: missing key also returns the supplied default
        String resultMissing = MetaUtils.getValueWithDefaultForNull(map, "missing", "default");
        assertEquals("default", resultMissing);
    }
}
