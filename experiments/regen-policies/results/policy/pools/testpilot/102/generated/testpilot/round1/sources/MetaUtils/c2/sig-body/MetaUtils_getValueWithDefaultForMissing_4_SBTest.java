package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MetaUtils_getValueWithDefaultForMissing_4_SBTest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Arrange: a map with a present key, a missing key, and a key mapped to null
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        map.put("nullValue", null);

        // Act & Assert: key is present – should return the associated value
        Integer presentResult = MetaUtils.getValueWithDefaultForMissing(map, "present", 99);
        assertEquals(Integer.valueOf(42), presentResult);

        // Act & Assert: key is missing – should return the supplied default
        Integer missingResult = MetaUtils.getValueWithDefaultForMissing(map, "missing", 99);
        assertEquals(Integer.valueOf(99), missingResult);

        // Act & Assert: key is present but maps to null – should return null (not the default)
        Integer nullResult = MetaUtils.getValueWithDefaultForMissing(map, "nullValue", 55);
        assertNull(nullResult);
    }
}
