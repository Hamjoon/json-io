package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_32_STest {

    // A simple dummy class used as the key for the custom writer map.
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClass() {
        // Arrange – create a builder and a custom writer implementation.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // JsonClassWriter is not a functional interface, so we must use an anonymous class.
        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(Object obj, JsonWriter writer) {
                // No‑op writer – just for testing that the reference is stored correctly.
            }
        };

        // Act – add the custom writer for Dummy.class.
        builder.addCustomWrittenClass(Dummy.class, customWriter);

        // Assert – the builder’s custom‑writer map contains the entry and the stored writer
        // is the same instance we added.
        assertNotNull("Builder should not be null", builder);
        assertNotNull("Custom writer map should not be null", builder.getCustomWriters());
        assertThat("Custom writer for Dummy.class should be the one we added",
                builder.getCustomWriters().get(Dummy.class), sameInstance(customWriter));

        // Build the options to ensure the builder still works after the addition.
        WriteOptions options = builder.build();
        assertNotNull("WriteOptions should not be null", options);
    }
}
