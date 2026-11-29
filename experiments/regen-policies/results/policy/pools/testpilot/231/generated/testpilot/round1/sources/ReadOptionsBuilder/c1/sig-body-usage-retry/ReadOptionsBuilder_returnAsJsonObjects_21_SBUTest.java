package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a builder and invoke the method under test
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJsonObjects();

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the options instance must not be null
        assertNotNull("ReadOptions should not be null", options);

        // The enum constant we expect
        Object expected = ReadOptions.ReturnType.JSON_OBJECTS;

        // Try to obtain the return type via a public getter first
        Object actual;
        try {
            Method getter = ReadOptions.class.getMethod("getReturnType");
            actual = getter.invoke(options);
        } catch (NoSuchMethodException nsme) {
            // No public getter – fall back to reflection on any field of the correct type
            Field returnTypeField = null;
            for (Field f : ReadOptions.class.getDeclaredFields()) {
                if (f.getType() == ReadOptions.ReturnType.class) {
                    returnTypeField = f;
                    break;
                }
            }
            assertNotNull("ReadOptions should contain a ReturnType field", returnTypeField);
            returnTypeField.setAccessible(true);
            actual = returnTypeField.get(options);
        }

        assertEquals("returnAsJsonObjects() should set returnType to JSON_OBJECTS",
                     expected, actual);
    }
}
