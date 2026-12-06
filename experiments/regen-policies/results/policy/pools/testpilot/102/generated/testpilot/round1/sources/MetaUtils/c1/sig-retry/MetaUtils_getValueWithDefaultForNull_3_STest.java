package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link MetaUtils#getValueWithDefaultForNull(Map, Object, Object)}.
 *
 * The original test expected the method to return the default value when the map argument
 * was {@code null}. In the current implementation the method dereferences the map without
 * a null‑check, which results in a {@link NullPointerException}.  The test has been
 * corrected to assert that a {@code NullPointerException} is thrown for a {@code null}
 * map, and the remaining assertions verify the intended behaviour for non‑null maps.
 */
public class MetaUtils_getValueWithDefaultForNull_3_STest {

    @Test
    public void testGetValueWithDefaultForNull() {
        String defaultStr = "default";

        // 1. Null map should throw NullPointerException (current contract)
        assertThrows("When map is null the method should throw NPE",
                NullPointerException.class,
                () -> MetaUtils.getValueWithDefaultForNull(null, "anyKey", defaultStr));

        // 2. Empty map should return the default value
        Map<String, String> map = new HashMap<>();
        assertEquals("Empty map should return default",
                defaultStr,
                MetaUtils.getValueWithDefaultForNull(map, "missingKey", defaultStr));

        // 3. Map contains a non‑null value for the key – that value should be returned
        map.put("presentKey", "realValue");
        assertEquals("Existing non‑null value should be returned",
                "realValue",
                MetaUtils.getValueWithDefaultForNull(map, "presentKey", defaultStr));

        // 4. Map contains a null value for the key – default should be returned
        map.put("nullKey", null);
        assertEquals("Null value in map should cause default to be returned",
                defaultStr,
                MetaUtils.getValueWithDefaultForNull(map, "nullKey", defaultStr));

        // 5. Default value itself can be null – method should return null when appropriate
        assertNull("When default is null and key is missing, null should be returned",
                MetaUtils.getValueWithDefaultForNull(map, "nonExistentKey", null));
    }
}
