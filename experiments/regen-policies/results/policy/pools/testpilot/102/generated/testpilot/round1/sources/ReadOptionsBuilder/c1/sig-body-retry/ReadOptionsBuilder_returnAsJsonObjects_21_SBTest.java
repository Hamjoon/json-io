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

        // Build the resulting ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the return type should be JSON_OBJECTS
        assertEquals(ReadOptions.ReturnType.JSON_OBJECTS, options.getReturnType());
    }
}
