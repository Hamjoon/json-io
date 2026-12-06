package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link ReadOptionsBuilder#returnAsJavaObjects()} correctly sets the
 * internal {@code returnType} to {@code JAVA_OBJECTS}.
 */
public class ReadOptionsBuilder_returnAsJavaObjects_22_SBDTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.returnAsJavaObjects();

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsInstance = optionsField.get(builder);

        // The 'options' object should have a private field named 'returnType'
        Field returnTypeField = optionsInstance.getClass().getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(optionsInstance);

        // Assert: the return type should be the enum constant JAVA_OBJECTS
        // The enum is defined as ReadOptions.ReturnType, but we compare by name to avoid
        // direct dependency on the enum class.
        assertNotNull("returnType should not be null", returnTypeValue);
        assertEquals("JAVA_OBJECTS", returnTypeValue.toString());
    }
}
