package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_STest {

    @Test
    public void testAddNonReferenceableClass() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // The method should be fluent – it must return the same builder instance
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify that the class is now treated as non‑referenceable
        ReadOptions options = builder.build();

        // The options should report the class as non‑referenceable
        assertFalse("String.class should be non‑referenceable after being added",
                options.isReferenceable(String.class));
    }
}
