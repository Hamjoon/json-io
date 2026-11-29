package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code returnAsJavaObjects()} method of {@link ReadOptionsBuilder}.
 * The method should set the internal {@code options.returnType} to {@code ReadOptions.ReturnType.JAVA_OBJECTS}.
 */
public class ReadOptionsBuilder_returnAsJavaObjects_21_SBTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.returnAsJavaObjects();

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null after calling returnAsJavaObjects()", options);

        // Use reflection again to read the 'returnType' field from the options object
        Field returnTypeField = options.getClass().getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnType = returnTypeField.get(options);
        assertNotNull("The returnType field should be set", returnType);

        // Verify that the return type is the expected enum constant
        // The enum's toString() yields the constant name, which should be "JAVA_OBJECTS"
        assertEquals("JAVA_OBJECTS", returnType.toString());
    }
}
