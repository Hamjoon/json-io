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

        JsonWriter.JsonClassWriter customWriter = (obj, out) -> {
            // No‑op writer – just for testing that the reference is stored correctly.
        };

        // Act – add the custom writer for Dummy.class and build the options.
        builder.addCustomWrittenClass(Dummy.class, customWriter);
        WriteOptions options = builder.build();

        // Assert – the custom writer map contains the entry and the stored writer is the same instance.
        assertNotNull("WriteOptions should not be null", options);
        assertNotNull("Custom writer map should not be null", options.getCustomWriters());
        assertThat("Custom writer for Dummy.class should be the one we added",
                options.getCustomWriters().get(Dummy.class), sameInstance(customWriter));
    }
}
