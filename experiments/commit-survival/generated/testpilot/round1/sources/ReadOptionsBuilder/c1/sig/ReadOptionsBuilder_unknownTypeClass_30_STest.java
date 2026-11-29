package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_30_STest {

    // Simple placeholder class used for the unknown‑type test
    private static class DummyUnknown {}

    @Test
    public void testUnknownTypeClass() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call the method under test and capture the returned builder (should be the same instance)
        ReadOptionsBuilder returned = builder.unknownTypeClass(DummyUnknown.class);
        assertSame("unknownTypeClass should return the same builder instance for chaining", builder, returned);

        // Build the options and verify that the unknown‑type class was stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("The unknown type class should be the one supplied to the builder",
                DummyUnknown.class, options.getUnknownTypeClass());
    }
}
