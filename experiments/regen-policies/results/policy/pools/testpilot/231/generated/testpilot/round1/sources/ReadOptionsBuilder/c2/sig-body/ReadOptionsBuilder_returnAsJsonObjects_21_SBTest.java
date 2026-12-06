package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.returnAsJsonObjects();

        // Build the ReadOptions instance to inspect its internal state
        ReadOptions options = builder.build();

        // Assert: the internal returnType should be JSON_OBJECTS
        // The field is package‑private, so we use reflection to read it.
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object actual = returnTypeField.get(options);

        assertEquals("returnAsJsonObjects() should set returnType to JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS, actual);
    }
}
