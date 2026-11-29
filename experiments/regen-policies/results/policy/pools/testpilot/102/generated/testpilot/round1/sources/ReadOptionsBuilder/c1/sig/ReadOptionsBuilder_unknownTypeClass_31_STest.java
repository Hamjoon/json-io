package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_unknownTypeClass_31_STest {

    @Test
    public void testUnknownTypeClass() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call unknownTypeClass and verify that the builder itself is returned (fluent API)
        ReadOptionsBuilder returned = builder.unknownTypeClass(Integer.class);
        assertSame("unknownTypeClass should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify that the unknown type class was stored correctly
        ReadOptions options = builder.build();
        assertEquals("The unknown type class should be Integer.class",
                Integer.class, options.getUnknownTypeClass());

        // Verify that passing null clears the setting
        ReadOptionsBuilder builder2 = new ReadOptionsBuilder();
        builder2.unknownTypeClass(null);
        ReadOptions options2 = builder2.build();
        assertNull("The unknown type class should be null after setting null",
                options2.getUnknownTypeClass());
    }
}
