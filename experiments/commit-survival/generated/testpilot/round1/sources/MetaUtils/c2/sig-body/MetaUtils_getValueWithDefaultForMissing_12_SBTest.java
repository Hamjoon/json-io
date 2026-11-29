package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

public class MetaUtils_getValueWithDefaultForMissing_12_SBTest {

    @Test
    public void testGetValueWithDefaultForMissing() {
        // Prepare a map with mixed content
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 42);
        map.put("nullValue", null);

        // 1. Key is present – should return the associated value
        Integer resultPresent = MetaUtils.getValueWithDefaultForMissing(map, "present", -1);
        assertEquals(Integer.valueOf(42), resultPresent);

        // 2. Key is present but maps to null – should return null (not the default)
        Integer resultNull = MetaUtils.getValueWithDefaultForMissing(map, "nullValue", -1);
        assertNull(resultNull);

        // 3. Key is missing – should return the supplied default value
        Integer resultMissing = MetaUtils.getValueWithDefaultForMissing(map, "missing", -1);
        assertEquals(Integer.valueOf(-1), resultMissing);

        // 4. Verify that the method works with different generic types (e.g., Boolean)
        Map<Integer, Boolean> boolMap = new HashMap<>();
        boolMap.put(1, Boolean.TRUE);
        Boolean boolResult = MetaUtils.getValueWithDefaultForMissing(boolMap, 2, Boolean.FALSE);
        assertEquals(Boolean.FALSE, boolResult);
    }
}
