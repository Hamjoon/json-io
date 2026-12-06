package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – pick a class that is easy to reference
        Class<?> targetClass = WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBTest.class;
        String field1 = "fieldOne";
        String method1 = "methodOne";
        String field2 = "fieldTwo";
        String method2 = "methodTwo";

        // Act – add two non‑standard getters for the same class
        WriteOptionsBuilder.addPermanentNonStandardGetter(targetClass, field1, method1);
        WriteOptionsBuilder.addPermanentNonStandardGetter(targetClass, field2, method2);

        // Use reflection to obtain the private static map that stores the registrations
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> outerMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);

        // Assert – the outer map contains an entry for our class
        assertTrue("Outer map should contain the target class", outerMap.containsKey(targetClass));

        // Retrieve the inner map for the class
        Map<String, String> innerMap = outerMap.get(targetClass);
        assertNotNull("Inner map for the target class should not be null", innerMap);

        // Verify both field‑to‑method mappings are present
        assertEquals("Method for fieldOne should match", method1, innerMap.get(field1));
        assertEquals("Method for fieldTwo should match", method2, innerMap.get(field2));

        // Verify the inner map size reflects both entries
        assertEquals("Inner map should contain exactly two entries", 2, innerMap.size());

        // Clean‑up – remove the test entry so it does not affect other tests
        outerMap.remove(targetClass);
    }
}
