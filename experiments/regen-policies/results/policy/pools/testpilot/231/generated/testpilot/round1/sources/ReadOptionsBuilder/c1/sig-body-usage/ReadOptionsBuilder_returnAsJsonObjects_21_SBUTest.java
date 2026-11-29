package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Arrange: create a builder and invoke the method under test
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsJsonObjects();

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal returnType field must be JSON_OBJECTS
        assertNotNull("ReadOptions should not be null", options);

        // Use reflection because the field is package‑private / not exposed via a getter
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(options);

        // The enum constant we expect
        Object expected = ReadOptions.ReturnType.JSON_OBJECTS;

        assertEquals("returnAsJsonObjects() should set returnType to JSON_OBJECTS",
                     expected, returnTypeValue);
    }
}
