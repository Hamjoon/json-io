package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_SBTest {

    // Simple dummy class used for the test
    private static class Dummy {}

    @Test
    public void testUnknownTypeClass() {
        // Arrange: create a builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the unknown type class to Dummy
        builder.unknownTypeClass(Dummy.class);

        // Build the options object
        ReadOptions options = builder.build();

        // Assert: the unknownTypeClass field inside the options should be Dummy.class
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("unknownTypeClass should be set to Dummy.class",
                Dummy.class, options.getUnknownTypeClass());
    }
}
