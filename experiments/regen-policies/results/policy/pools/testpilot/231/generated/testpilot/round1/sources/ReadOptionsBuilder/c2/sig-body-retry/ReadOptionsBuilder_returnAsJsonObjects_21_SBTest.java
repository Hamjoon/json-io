package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_returnAsJsonObjects_21_SBTest {

    @Test
    public void testReturnAsJsonObjects() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        builder.returnAsJsonObjects();

        // Build the ReadOptions instance to inspect its internal state
        ReadOptions options = builder.build();

        // Assert: the return type should be JSON_OBJECTS.
        // ReadOptions now exposes the return type via a public getter.
        assertEquals("returnAsJsonObjects() should set returnType to JSON_OBJECTS",
                ReadOptions.ReturnType.JSON_OBJECTS,
                options.getReturnType());
    }
}
