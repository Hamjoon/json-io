package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(Class, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_15_SBDTest {

    /** Simple POJO used for serialization. */
    public static class Sample {
        public int id = 42;
    }

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and register an alias for Sample.class
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(Sample.class, "S");
        WriteOptions options = builder.build();

        // Act: serialize an instance of Sample using the built options
        Sample sample = new Sample();
        String json = JsonWriter.objectToJson(sample, options);

        // Assert: the generated JSON should contain the alias "S" instead of the fully‑qualified class name
        // The json‑io format includes a "$type" field with the class name (or alias) when type information is emitted.
        // By default, type information is emitted for non‑primitive objects, so we expect something like:
        // {"$type":"S","id":42}
        assertThat("JSON should contain the alias 'S' for the Sample type", json, containsString("\"$type\":\"S\""));
        // Also ensure the original class name does NOT appear
        assertFalse("JSON should not contain the original class name", json.contains(Sample.class.getName()));
    }
}
