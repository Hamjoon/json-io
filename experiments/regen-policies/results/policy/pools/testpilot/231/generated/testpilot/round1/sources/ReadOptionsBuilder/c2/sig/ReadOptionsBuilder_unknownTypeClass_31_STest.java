package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_STest {

    @Test
    public void testUnknownTypeClass() {
        // Arrange – create a builder and a sample class to use as the unknown‑type placeholder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> placeholder = java.util.Date.class;

        // Act – invoke the method under test
        ReadOptionsBuilder returned = builder.unknownTypeClass(placeholder);

        // Assert – the method should be fluent (return the same builder)
        assertSame("unknownTypeClass should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify that the unknown‑type class was stored correctly
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("The unknown‑type class should be the one supplied to the builder",
                     placeholder, options.getUnknownTypeClass());
    }
}
