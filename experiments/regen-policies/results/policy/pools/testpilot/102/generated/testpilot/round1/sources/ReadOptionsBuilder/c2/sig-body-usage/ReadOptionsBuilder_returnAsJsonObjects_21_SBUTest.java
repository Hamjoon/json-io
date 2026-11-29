package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBUTest {

    @Test
    public void testReturnAsJsonObjects() throws Exception {
        // Create a new builder and invoke the method under test
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.returnAsJsonObjects();

        // The method should be fluent – it must return the same builder instance
        assertSame("returnAsJsonObjects should return the same builder instance", builder, returned);

        // Build the ReadOptions object
        ReadOptions options = builder.build();

        // Use reflection to read the private 'returnType' field
        Field returnTypeField = ReadOptions.class.getDeclaredField("returnType");
        returnTypeField.setAccessible(true);
        Object actualReturnType = returnTypeField.get(options);

        // Verify that the return type is set to JSON_OBJECTS
        assertEquals("Return type should be JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                actualReturnType);
    }
}
