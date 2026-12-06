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

        // When the key exists, the method should return the associated value
        Integer resultPresent = MetaUtils.getValueWithDefaultForMissing(map, "present", -1);
        assertEquals("Should return the existing value for a present key", Integer.valueOf(42), resultPresent);

        // When the key is missing, the method should return the supplied default value
        Integer resultMissing = MetaUtils.getValueWithDefaultForMissing(map, "absent", -1);
        assertEquals("Should return the default value for a missing key", Integer.valueOf(-1), resultMissing);

        // When the map itself is null, the method should also return the default value
        Integer resultNullMap = MetaUtils.getValueWithDefaultForMissing(null, "anyKey", 99);
        assertEquals("Should return the default value when map is null", Integer.valueOf(99), resultNullMap);
    }
}
