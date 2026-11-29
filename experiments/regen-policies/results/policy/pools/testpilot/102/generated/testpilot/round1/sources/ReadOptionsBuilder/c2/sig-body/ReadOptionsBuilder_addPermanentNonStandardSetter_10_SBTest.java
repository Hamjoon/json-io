package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentNonStandardSetter(Class, String, String)}.
 */
public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SBTest {

    /** Simple dummy class used as a key in the non‑standard setter map. */
    public static class Dummy {
        public String field;
        public String other;
    }

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Obtain the private static map that stores the permanent non‑standard setters.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state before the test runs.
        baseMap.clear();

        // 1️⃣ Add first mapping and verify.
        ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "field", "alias1");
        assertTrue("Map should contain Dummy class after first addition", baseMap.containsKey(Dummy.class));
        Map<String, String> dummyMap = baseMap.get(Dummy.class);
        assertEquals("Inner map should contain exactly one entry after first addition", 1, dummyMap.size());
        assertEquals("Alias for 'field' should be 'alias1'", "alias1", dummyMap.get("field"));

        // 2️⃣ Add a second field for the same class and verify both are present.
        ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "other", "alias2");
        assertEquals("Inner map should contain two entries after second addition", 2, dummyMap.size());
        assertEquals("Alias for 'other' should be 'alias2'", "alias2", dummyMap.get("other"));
        assertEquals("Alias for 'field' should remain 'alias1'", "alias1", dummyMap.get("field"));

        // 3️⃣ Override the alias for an existing field and verify the update.
        ReadOptionsBuilder.addPermanentNonStandardSetter(Dummy.class, "field", "alias3");
        assertEquals("Inner map should still contain two entries after override", 2, dummyMap.size());
        assertEquals("Alias for 'field' should be updated to 'alias3'", "alias3", dummyMap.get("field"));
        assertEquals("Alias for 'other' should remain 'alias2'", "alias2", dummyMap.get("other"));

        // Clean up to avoid side‑effects for other tests.
        baseMap.clear();
    }
}
