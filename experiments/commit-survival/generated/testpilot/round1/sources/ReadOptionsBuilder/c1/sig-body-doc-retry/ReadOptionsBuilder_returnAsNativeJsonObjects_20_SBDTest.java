package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBDTest {

    @Test
    public void testReturnAsNativeJsonObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.returnAsNativeJsonObjects();

        // Assert: the internal ReadOptions instance must have its returnType set to JSON_OBJECTS
        // The builder keeps a private field named "options" of type ReadOptions.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("ReadOptions instance should not be null", optionsObj);
        assertTrue("ReadOptions instance should be of type ReadOptions", optionsObj instanceof ReadOptions);

        // The ReadOptions class exposes the return type via a getter (getReturnType()).
        Method getReturnTypeMethod = ReadOptions.class.getDeclaredMethod("getReturnType");
        getReturnTypeMethod.setAccessible(true);
        Object returnType = getReturnTypeMethod.invoke(optionsObj);

        // Verify that the return type is the expected enum constant.
        assertEquals("returnAsNativeJsonObjects() should set return type to JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS, returnType);
    }
}
