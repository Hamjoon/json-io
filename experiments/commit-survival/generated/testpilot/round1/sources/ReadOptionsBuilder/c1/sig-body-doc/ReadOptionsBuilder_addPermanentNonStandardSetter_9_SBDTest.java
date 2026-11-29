package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_9_SBDTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Obtain the private static BASE_NONSTANDARD_SETTERS map via reflection
        Field baseField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) baseField.get(null);

        // Ensure a clean state before the test
        baseMap.clear();

        // First registration
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "cause", "initCause");

        // Verify the entry exists
        Map<String, String> throwableMap = baseMap.get(Throwable.class);
        assertNotNull("Inner map for Throwable should have been created", throwableMap);
        assertEquals("initCause", throwableMap.get("cause"));

        // Second registration for the same class
        ReadOptionsBuilder.addPermanentNonStandardSetter(Throwable.class, "message", "setMessage");

        // Verify both entries are present
        assertEquals(2, throwableMap.size());
        assertEquals("initCause", throwableMap.get("cause"));
        assertEquals("setMessage", throwableMap.get("message"));
    }
}
