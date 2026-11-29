package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SBDTest {

    // Simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = Dummy.class;
        String fieldName = "myField";
        String methodName = "myMethod";

        // Act
        builder.addNonStandardGetter(targetClass, fieldName, methodName);
        // Build the options object – the concrete type is WriteOptions (package‑private)
        Object writeOptions = builder.build();

        // Use reflection to obtain the private 'nonStandardGetters' map from WriteOptions
        Field nonStandardGettersField = writeOptions.getClass()
                .getDeclaredField("nonStandardGetters");
        nonStandardGettersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> outerMap =
                (Map<Class<?>, Map<String, String>>) nonStandardGettersField.get(writeOptions);

        // Assert that the outer map contains an entry for the Dummy class
        assertTrue("outer map should contain the target class",
                outerMap.containsKey(targetClass));

        // Retrieve the inner map for Dummy and verify the field‑to‑method mapping
        Map<String, String> innerMap = outerMap.get(targetClass);
        assertNotNull("inner map for target class should not be null", innerMap);
        assertEquals("inner map should contain the correct method name for the field",
                methodName, innerMap.get(fieldName));
    }
}
