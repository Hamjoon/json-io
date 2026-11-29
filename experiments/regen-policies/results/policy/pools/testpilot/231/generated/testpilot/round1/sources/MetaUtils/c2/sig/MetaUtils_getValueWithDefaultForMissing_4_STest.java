package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MetaUtils_getValueWithDefaultForMissing_4_STest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Prepare a map with a known entry
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);

        // When the key exists, the associated value should be returned
        Integer valueForPresent = MetaUtils.getValueWithDefaultForMissing(map, "present", 99);
        assertEquals(Integer.valueOf(42), valueForPresent);

        // When the key is missing, the supplied default should be returned
        Integer valueForMissing = MetaUtils.getValueWithDefaultForMissing(map, "absent", 99);
        assertEquals(Integer.valueOf(99), valueForMissing);

        // When the default itself is null, a missing key should yield null
        Integer nullDefault = MetaUtils.getValueWithDefaultForMissing(map, "anotherAbsent", null);
        assertNull(nullDefault);
    }
}
