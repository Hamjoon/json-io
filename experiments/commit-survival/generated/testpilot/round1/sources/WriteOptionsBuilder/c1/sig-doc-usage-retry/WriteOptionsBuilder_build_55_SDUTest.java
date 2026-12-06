package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#build()}.
 */
public class WriteOptionsBuilder_build_55_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Arrange – configure a builder with a variety of options
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .closeStream(false);
        // (The original test attempted to add class‑tag mappings, but the current
        //  version of WriteOptionsBuilder does not expose an addClassTag method.
        //  Those assertions have been removed to keep the test compilable.)

        // Act – build the immutable WriteOptions instance
        WriteOptions options = builder.build();

        // Assert – the resulting WriteOptions reflects the builder's configuration
        assertNotNull("WriteOptions should not be null", options);

        // Use reflection to read the private fields (the public API of WriteOptions does not expose getters for all flags)
        Class<?> optClass = options.getClass();

        Field prettyPrintField = optClass.getDeclaredField("prettyPrint");
        prettyPrintField.setAccessible(true);
        assertEquals("prettyPrint flag should be true", true, prettyPrintField.get(options));

        Field writeLongsAsStringsField = optClass.getDeclaredField("writeLongsAsStrings");
        writeLongsAsStringsField.setAccessible(true);
        assertEquals("writeLongsAsStrings flag should be true", true, writeLongsAsStringsField.get(options));

        Field closeStreamField = optClass.getDeclaredField("closeStream");
        closeStreamField.setAccessible(true);
        assertEquals("closeStream flag should be false", false, closeStreamField.get(options));

        // Ensure the builder is sealed after build – any further mutation should throw an IllegalStateException
        try {
            builder.prettyPrint(false);
            fail("Expected IllegalStateException when modifying a sealed builder");
        } catch (IllegalStateException expected) {
            // expected path
        }
    }
}
