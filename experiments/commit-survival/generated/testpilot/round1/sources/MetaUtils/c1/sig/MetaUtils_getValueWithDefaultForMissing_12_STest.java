package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#getValueWithDefaultForMissing(Map, Object, Object)}.
 */
public class MetaUtils_getValueWithDefaultForMissing_12_STest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Arrange: a map with a single entry
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 7);

        // Act & Assert: key is present → returns the associated value
        Integer resultPresent = MetaUtils.getValueWithDefaultForMissing(map, "present", 99);
        assertEquals("Should return the value associated with the existing key", Integer.valueOf(7), resultPresent);

        // Act & Assert: key is missing → returns the supplied default value
        Integer resultMissing = MetaUtils.getValueWithDefaultForMissing(map, "missing", 99);
        assertEquals("Should return the default value when the key is absent", Integer.valueOf(99), resultMissing);

        // Act & Assert: default value can be null and is returned when key is missing
        Integer resultMissingNullDefault = MetaUtils.getValueWithDefaultForMissing(map, "anotherMissing", null);
        assertNull("Should return null when the default value is null and the key is absent", resultMissingNullDefault);
    }
}
