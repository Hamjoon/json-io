package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBUTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Create a new builder and invoke the method under test
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.returnAsJsonObjects();

        // The method should be fluent – it must return the same builder instance
        assertSame("returnAsJsonObjects should return the same builder instance", builder, returned);

        // Build the ReadOptions object
        ReadOptions options = builder.build();

        // Verify that the return type is set to JSON_OBJECTS using the public accessor
        assertEquals("Return type should be JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType());
    }
}
