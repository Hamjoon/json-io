package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SBDTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Arrange: pick a class and field/alias names
        Class<?> targetClass = Throwable.class;
        String fieldName = "cause";
        String alias = "initCause";

        // Use reflection to obtain the internal map that stores the non‑standard setters
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Class<?>, Map<String, String>> baseMap =
                (ConcurrentHashMap<Class<?>, Map<String, String>>) mapField.get(null);

        // Ensure a clean state for the test class
        baseMap.remove(targetClass);

        // Act: add the non‑standard setter
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, alias);

        // Assert: the map now contains an entry for the target class
        assertTrue("BASE_NONSTANDARD_SETTERS should contain the target class after addition",
                baseMap.containsKey(targetClass));

        Map<String, String> classMap = baseMap.get(targetClass);
        assertNotNull("Class specific map must not be null", classMap);
        assertEquals("Alias for the field must match the one supplied",
                alias, classMap.get(fieldName));
    }
}
