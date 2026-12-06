package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_STest {

    @Test
    public void testAddNonReferenceableClass() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The method should be fluent – it must return the same builder instance
        WriteOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify that the class is now treated as non‑referenceable
        WriteOptions options = builder.build();

        // The options should report the class as non‑referenceable
        assertFalse("String.class should be non‑referenceable after being added",
                options.isReferenceable(String.class));
    }
}
