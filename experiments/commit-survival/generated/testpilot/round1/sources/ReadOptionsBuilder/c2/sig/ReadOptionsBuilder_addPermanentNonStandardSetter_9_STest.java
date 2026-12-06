package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_9_STest {

    // Simple dummy class used only for the test
    public static class DummyClass {
        public String myField;
    }

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Ensure the static map is clean before we start (in case other tests have polluted it)
        // The map is private; we clear it via reflection.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> outerMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);
        outerMap.clear();

        // Add a permanent non‑standard setter for DummyClass
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyClass.class, "myField", "myAlias");

        // Verify that the outer map now contains an entry for DummyClass
        assertTrue("Outer map should contain DummyClass entry", outerMap.containsKey(DummyClass.class));

        // Verify the inner map contains the correct field → alias mapping
        Map<String, String> innerMap = outerMap.get(DummyClass.class);
        assertNotNull("Inner map for DummyClass should not be null", innerMap);
        assertEquals("Alias for 'myField' should be 'myAlias'", "myAlias", innerMap.get("myField"));

        // Add a second mapping for the same class and verify both are present
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyClass.class, "otherField", "otherAlias");
        assertEquals("Inner map should now contain two entries", 2, innerMap.size());
        assertEquals("Alias for 'otherField' should be 'otherAlias'", "otherAlias", innerMap.get("otherField"));
    }
}
