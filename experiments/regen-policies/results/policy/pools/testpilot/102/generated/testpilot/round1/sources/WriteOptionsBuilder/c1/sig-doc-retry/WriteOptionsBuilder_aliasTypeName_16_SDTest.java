package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_SDTest {

    // Simple class used for aliasing
    private static class DummyClass {}

    @Test
    public void testAliasTypeName() {
        DummyClass dummy = new DummyClass();

        // Build options with an alias for DummyClass
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(DummyClass.class, "D");

        WriteOptions options = builder.build();

        // Serialize using the options and verify the alias appears in the JSON
        String json = JsonWriter.objectToJson(dummy, options);
        assertTrue("JSON should contain alias \"D\" for DummyClass", json.contains("\"@type\":\"D\""));

        // Verify that adding a second alias for the same class overwrites the first one
        builder.aliasTypeName(DummyClass.class, "Dummy");
        WriteOptions options2 = builder.build();

        String json2 = JsonWriter.objectToJson(dummy, options2);
        assertTrue("JSON should contain the overwritten alias \"Dummy\" for DummyClass", json2.contains("\"@type\":\"Dummy\""));
    }
}
