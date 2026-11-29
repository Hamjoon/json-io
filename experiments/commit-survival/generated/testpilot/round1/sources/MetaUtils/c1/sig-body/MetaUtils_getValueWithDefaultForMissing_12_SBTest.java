package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForMissing_12_SBTest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Arrange: create a map with a known entry
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);

        // Act & Assert: key is present – should return the stored value
        Integer resultPresent = MetaUtils.getValueWithDefaultForMissing(map, "present", -1);
        assertEquals("When key exists, the stored value should be returned", Integer.valueOf(42), resultPresent);

        // Act & Assert: key is missing – should return the supplied default
        Integer resultMissing = MetaUtils.getValueWithDefaultForMissing(map, "absent", -1);
        assertEquals("When key is missing, the default value should be returned", Integer.valueOf(-1), resultMissing);

        // Additional scenario: default value is null
        Integer resultMissingNullDefault = MetaUtils.getValueWithDefaultForMissing(map, "absent", null);
        assertNull("When default is null and key is missing, null should be returned", resultMissingNullDefault);

        // Additional scenario: map contains a null value for a key
        map.put("nullValue", null);
        Integer resultNullValue = MetaUtils.getValueWithDefaultForMissing(map, "nullValue", -1);
        assertNull("When key exists with a null value, null should be returned (not the default)", resultNullValue);
    }
}
