package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForMissing_4_STest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Arrange: a map with a single entry
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);

        // Act & Assert: key is present – should return the associated value
        Integer valueWhenPresent = MetaUtils.getValueWithDefaultForMissing(map, "present", 99);
        assertEquals(Integer.valueOf(42), valueWhenPresent);

        // Act & Assert: key is missing – should return the supplied default value
        Integer valueWhenMissing = MetaUtils.getValueWithDefaultForMissing(map, "absent", 99);
        assertEquals(Integer.valueOf(99), valueWhenMissing);

        // Act & Assert: default value can be null and is returned when key is missing
        Integer nullDefault = MetaUtils.getValueWithDefaultForMissing(map, "anotherAbsent", null);
        assertNull(nullDefault);
    }
}
