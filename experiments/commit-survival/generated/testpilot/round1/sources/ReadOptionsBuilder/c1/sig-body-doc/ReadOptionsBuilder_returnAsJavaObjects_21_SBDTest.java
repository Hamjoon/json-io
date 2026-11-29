package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJavaObjects_21_SBDTest {

    @Test
    public void testReturnAsJavaObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.returnAsJavaObjects();

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", optionsObj);
        assertTrue("The internal options object should be of type ReadOptions", optionsObj instanceof ReadOptions);
        ReadOptions options = (ReadOptions) optionsObj;

        // Use reflection again to read the private 'returnType' field from ReadOptions
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(options);

        // Assert: the return type should be the enum constant JAVA_OBJECTS
        assertEquals("returnAsJavaObjects() should set returnType to JAVA_OBJECTS",
                ReadOptions.ReturnType.JAVA_OBJECTS, returnTypeValue);
    }
}
