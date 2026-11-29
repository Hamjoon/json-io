package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsNativeJsonObjects_20_SBDUTest {

    @Test
    public void testReturnAsNativeJsonObjects() throws Exception {
        // Arrange: create a new builder and enable native JSON object return type
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.returnAsNativeJsonObjects();

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal returnType field must be JSON_OBJECTS
        // Use reflection because the field is package‑private / private in the library
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object returnTypeValue = returnTypeField.get(options);

        // The enum type is ReadOptions.ReturnType, compare with the expected constant
        assertNotNull("returnType should not be null", returnTypeValue);
        assertEquals("Return type should be JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                returnTypeValue);
    }
}
