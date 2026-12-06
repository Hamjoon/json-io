package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBTest {

    @Test
    public void testReturnAsNativeJsonObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.returnAsNativeJsonObjects();

        // Try to obtain the built ReadOptions instance.
        // json‑io's builder normally provides a build() method; if it does not,
        // fall back to accessing the private 'options' field directly.
        Object readOptions;
        try {
            Method buildMethod = builder.getClass().getMethod("build");
            readOptions = buildMethod.invoke(builder);
        } catch (NoSuchMethodException e) {
            Field optionsField = builder.getClass().getDeclaredField("options");
            optionsField.setAccessible(true);
            readOptions = optionsField.get(builder);
        }

        assertNotNull("ReadOptions instance should not be null", readOptions);
        assertTrue("ReadOptions instance should be of type ReadOptions",
                readOptions instanceof ReadOptions);

        // Verify that the return type has been set to JSON_OBJECTS
        Field returnTypeField = readOptions.getClass().getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnType = returnTypeField.get(readOptions);

        assertEquals("returnAsNativeJsonObjects() should set return type to JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS, returnType);
    }
}
