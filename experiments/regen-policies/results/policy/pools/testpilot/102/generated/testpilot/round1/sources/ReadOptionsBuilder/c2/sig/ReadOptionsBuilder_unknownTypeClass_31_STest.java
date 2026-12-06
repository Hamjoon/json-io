package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_STest {

    // Dummy class used to verify that the unknown type class is stored correctly
    private static class DummyUnknown {}

    @Test
    public void testUnknownTypeClass() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call unknownTypeClass and verify the fluent return value
        ReadOptionsBuilder returned = builder.unknownTypeClass(DummyUnknown.class);
        assertSame("unknownTypeClass should return the same builder instance for chaining", builder, returned);

        // Build the ReadOptions and verify that the unknown type class was recorded
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after building", options);
        assertEquals("The unknown type class should be the one supplied to the builder",
                DummyUnknown.class, options.getUnknownTypeClass());
    }
}
