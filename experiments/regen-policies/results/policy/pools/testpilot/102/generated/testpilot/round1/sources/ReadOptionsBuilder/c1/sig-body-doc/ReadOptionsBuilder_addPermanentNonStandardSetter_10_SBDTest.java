package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentNonStandardSetter_10_SBDTest {

    @Test
    public void testAddPermanentNonStandardSetter() throws Exception {
        // Arrange: pick a class and define a field/alias pair
        Class<?> targetClass = Throwable.class;
        String fieldName = "cause";
        String aliasName = "initCause";

        // Act: invoke the static method under test
        ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, fieldName, aliasName);

        // Use reflection to obtain the private static map that stores the registrations
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        try {
            // Assert: the map contains an entry for the target class
            assertNotNull("BASE_NONSTANDARD_SETTERS should contain an entry for the target class", baseMap.get(targetClass));

            // Assert: the inner map contains the expected field‑to‑alias mapping
            Map<String, String> innerMap = baseMap.get(targetClass);
            assertEquals("Alias for the field should match the one supplied", aliasName, innerMap.get(fieldName));

            // Additional sanity check: adding a second mapping for the same class does not remove the first
            String secondField = "message";
            String secondAlias = "setMessage";
            ReadOptionsBuilder.addPermanentNonStandardSetter(targetClass, secondField, secondAlias);
            assertEquals("Second alias should be stored correctly", secondAlias, innerMap.get(secondField));
            assertEquals("First alias should still be present", aliasName, innerMap.get(fieldName));
        } finally {
            // Clean‑up: remove the test data to avoid side‑effects on other tests
            baseMap.remove(targetClass);
        }
    }
}
