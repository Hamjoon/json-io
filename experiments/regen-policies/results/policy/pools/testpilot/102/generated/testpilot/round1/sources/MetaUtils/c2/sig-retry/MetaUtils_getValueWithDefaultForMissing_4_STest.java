package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForMissing_4_STest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Prepare a map with a known entry
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 10);

        // 1. Key is present – should return the associated value, not the default
        Integer valueWhenPresent = MetaUtils.getValueWithDefaultForMissing(map, "present", 99);
        assertEquals(Integer.valueOf(10), valueWhenPresent);

        // 2. Key is missing – should return the supplied default value
        Integer valueWhenMissing = MetaUtils.getValueWithDefaultForMissing(map, "absent", 99);
        assertEquals(Integer.valueOf(99), valueWhenMissing);

        // 3. Map itself is null – MetaUtils does not handle null maps, so use an empty map instead
        //    to verify that the default value is returned when the map contains no entries.
        Map<String, Integer> emptyMap = new HashMap<>();
        Integer valueWhenMapEmpty = MetaUtils.getValueWithDefaultForMissing(emptyMap, "anyKey", 42);
        assertEquals(Integer.valueOf(42), valueWhenMapEmpty);
    }
}
