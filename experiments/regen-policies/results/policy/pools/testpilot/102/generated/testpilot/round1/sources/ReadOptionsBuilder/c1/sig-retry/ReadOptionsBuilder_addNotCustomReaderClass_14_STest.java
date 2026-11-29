package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_STest {

    @Test
    public void testAddNotCustomReaderClass() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class and verify the fluent API returns the same builder instance
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);
        assertSame("addNotCustomReaderClass should return the same builder for chaining", builder, returned);

        // Add a second class to ensure multiple entries are handled correctly
        builder.addNotCustomReaderClass(Integer.class);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Assert: the internal not‑custom‑reader set contains the added classes
        assertThat("The not‑custom‑reader set should contain String.class",
                options.getNotCustomReaderClassSet(), hasItem(String.class));
        assertThat("The not‑custom‑reader set should contain Integer.class",
                options.getNotCustomReaderClassSet(), hasItem(Integer.class));

        // Assert: the set behaves like a Set (no duplicates)
        builder.addNotCustomReaderClass(String.class); // add duplicate
        ReadOptions optionsAfterDuplicate = builder.build();
        assertEquals("Duplicate additions should not increase the set size",
                2, optionsAfterDuplicate.getNotCustomReaderClassSet().size());
    }
}
