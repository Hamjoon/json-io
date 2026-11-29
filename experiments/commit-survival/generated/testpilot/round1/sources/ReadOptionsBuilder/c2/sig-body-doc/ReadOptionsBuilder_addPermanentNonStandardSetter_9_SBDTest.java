package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_9_SBDTest {

    // Simple dummy class used only for testing the registration mechanism
    private static class Dummy {}

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – obtain the private static map that stores the registrations
        // -----------------------------------------------------------------
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Class<?>, ConcurrentMap<String, String>> baseMap =
                (ConcurrentMap<Class<?>, ConcurrentMap<String, String>>) mapField.get(null);

        // Ensure a clean state for the test
        baseMap.clear();

        Class<?> targetClass = Dummy.class;
        String fieldName = "myField";
        String aliasName = "setMyField";

        // -----------------------------------------------------------------
        // Act – register a non‑standard setter
        // -----------------------------------------------------------------
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, aliasName);

        // -----------------------------------------------------------------
        // Assert – the internal map contains the expected entry
        // -----------------------------------------------------------------
        ConcurrentMap<String, String> innerMap = baseMap.get(targetClass);
        assertNotNull("Inner map for the target class should have been created", innerMap);
        assertEquals("Alias should be stored for the given field name",
                aliasName, innerMap.get(fieldName));

        // Verify that no other classes were unintentionally affected
        assertEquals("Only one class should be present in the base map", 1, baseMap.size());
    }
}
