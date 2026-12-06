package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReadOptionsBuilder_addNonReferenceableClass_48_STest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class that should be treated as non‑referenceable
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(Integer.class);

        // Assert: the builder returns itself (fluent API)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Build the ReadOptions and verify the class is recorded
        ReadOptions options = builder.build();

        // The internal set of non‑referenceable classes must contain the class we added
        assertThat("Non‑referenceable classes should contain Integer.class",
                options.getNonReferenceableClasses(),
                Matchers.hasItem(Integer.class));
    }
}
