package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ReadOptionsBuilder_addNonReferenceableClass_47_SDTest {

    @Test
    public void testAddNonReferenceableClass() {
        // Create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify fluent return value
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Add a second class using method chaining
        builder.addNonReferenceableClass(Integer.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);

        // Verify that both classes are present in the non‑referenceable set
        assertThat("Non‑referenceable classes should contain String.class",
                options.getNonReferenceableClasses(),
                Matchers.hasItem(String.class));

        assertThat("Non‑referenceable classes should contain Integer.class",
                options.getNonReferenceableClasses(),
                Matchers.hasItem(Integer.class));

        // Verify that the set contains exactly the two classes we added
        assertEquals("Non‑referenceable class set size should be 2",
                2,
                options.getNonReferenceableClasses().size());
    }
}
