package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForMissing_4_SBTest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Arrange: a map with a single entry
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 10);

        // Act & Assert: key is present – should return the stored value
        Integer valueForPresent = MetaUtils.getValueWithDefaultForMissing(map, "present", 99);
        assertEquals("When the key exists, the method should return the associated value.", Integer.valueOf(10), valueForPresent);

        // Act & Assert: key is missing – should return the supplied default
        Integer valueForMissing = MetaUtils.getValueWithDefaultForMissing(map, "missing", 99);
        assertEquals("When the key is absent, the method should return the default value.", Integer.valueOf(99), valueForMissing);
    }
}
