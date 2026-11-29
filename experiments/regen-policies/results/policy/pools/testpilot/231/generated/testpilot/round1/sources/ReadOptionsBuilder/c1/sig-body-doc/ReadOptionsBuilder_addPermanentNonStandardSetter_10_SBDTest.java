package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SBDTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Use Throwable as a representative class that already has a known non‑standard setter.
        Class<?> testClass = Throwable.class;
        String field1 = "cause";
        String alias1 = "initCause";
        String field2 = "message";
        String alias2 = "setMessage";

        // Obtain the private static BASE_NONSTANDARD_SETTERS map via reflection.
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the test class.
        baseMap.remove(testClass);

        // First addition.
        ReadOptionsBuilder.addPermanentNonStandardSetter(testClass, field1, alias1);
        Map<String, String> innerMap = baseMap.get(testClass);
        assertNotNull("Inner map should be created after first addition", innerMap);
        assertEquals("Alias for first field should match", alias1, innerMap.get(field1));

        // Second addition for the same class.
        ReadOptionsBuilder.addPermanentNonStandardSetter(testClass, field2, alias2);
        // The same inner map should now contain both entries.
        assertEquals("Alias for second field should match", alias2, innerMap.get(field2));
        assertEquals("First entry should still be present", alias1, innerMap.get(field1));
        assertEquals("Inner map should contain exactly two entries", 2, innerMap.size());
    }
}
