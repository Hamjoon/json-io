package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SBDTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Obtain the private static BASE_NONSTANDARD_SETTERS map via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state before the test
        baseMap.clear();

        // First registration
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "cause", "initCause");

        // Verify the entry was added
        Map<String, String> throwableMap = baseMap.get(Throwable.class);
        assertNotNull("Map for Throwable should exist after registration", throwableMap);
        assertEquals("initCause", throwableMap.get("cause"));

        // Second registration for a different field on the same class
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "message", "setMessage");

        // Verify both entries are present
        assertEquals(2, throwableMap.size());
        assertEquals("initCause", throwableMap.get("cause"));
        assertEquals("setMessage", throwableMap.get("message"));
    }
}
