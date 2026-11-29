package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_STest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Verify that the fluent return is the same instance
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Add a second class to ensure the internal collection can hold multiple entries
        builder.addNonReferenceableClass(Integer.class);

        // Build the ReadOptions to inspect the configured non‑referenceable classes
        ReadOptions options = builder.build();

        // Assert: the options contain both classes we added
        assertNotNull("ReadOptions should not be null", options);
        assertThat("Non‑referenceable classes should contain String.class",
                options.getNonReferenceableClasses(), hasItem(String.class));
        assertThat("Non‑referenceable classes should contain Integer.class",
                options.getNonReferenceableClasses(), hasItem(Integer.class));

        // Assert: the collection size matches the number of distinct classes added
        assertEquals("There should be exactly two non‑referenceable classes",
                2, options.getNonReferenceableClasses().size());
    }
}
