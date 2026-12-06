package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_30_STest {

    /** Simple placeholder class used for the unknown‑type test. */
    public static class DummyUnknown {}

    @Test
    public void testUnknownTypeClass() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – set the unknown‑type class and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.unknownTypeClass(DummyUnknown.class);

        // Assert – the builder returned is the same instance (method is fluent)
        assertSame("unknownTypeClass should return the same builder instance", builder, returned);

        // Build the options and verify that the unknown‑type class is stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("The unknown‑type class should be the one supplied to the builder",
                DummyUnknown.class, options.getUnknownTypeClass());
    }
}
