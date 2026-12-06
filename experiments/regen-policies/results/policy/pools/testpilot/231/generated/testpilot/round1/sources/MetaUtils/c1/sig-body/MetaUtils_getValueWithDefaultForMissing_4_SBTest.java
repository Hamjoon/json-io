package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MetaUtils#getValueWithDefaultForMissing(Map, Object, Object)}.
 */
public class MetaUtils_getValueWithDefaultForMissing_4_SBTest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Arrange: a map with a single entry
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);

        // Act & Assert: key is present → returns the stored value
        Integer presentResult = MetaUtils.getValueWithDefaultForMissing(map, "present", -1);
        assertEquals("Should return the value associated with the existing key", Integer.valueOf(42), presentResult);

        // Act & Assert: key is missing → returns the supplied default
        Integer missingResult = MetaUtils.getValueWithDefaultForMissing(map, "missing", -1);
        assertEquals("Should return the default value when the key is absent", Integer.valueOf(-1), missingResult);

        // Additional edge case: map contains the key with a null value
        map.put("nullValue", null);
        Integer nullResult = MetaUtils.getValueWithDefaultForMissing(map, "nullValue", 99);
        assertNull("Should return null when the key exists but its value is null", nullResult);
    }
}
