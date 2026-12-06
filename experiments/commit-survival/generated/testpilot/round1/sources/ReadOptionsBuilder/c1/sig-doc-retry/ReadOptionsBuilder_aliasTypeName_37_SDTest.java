package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SDTest {

    // Simple POJO used for the alias test
    public static class Sample {
        public String value;
        // No‑arg constructor required by JsonIo
        public Sample() {}
    }

    @Test
    public void testAliasTypeName() throws Exception {
        // Build a ReadOptions instance that knows the alias "SAMPLE" for Sample.class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName(Sample.class.getName(), "SAMPLE");
        ReadOptions options = builder.build();

        // JSON that uses the alias instead of the fully‑qualified class name
        String json = "{\"@type\":\"SAMPLE\",\"value\":\"testValue\"}";

        // Deserialize using the options that contain the alias mapping.
        // The JsonIo API in the version used requires the root class as the third argument.
        Sample sample = JsonIo.read(json, options, Sample.class);

        // Verify that the alias was correctly resolved to the Sample class
        assertNotNull("Deserialization should not return null", sample);
        assertEquals("The field 'value' should be populated from JSON", "testValue", sample.value);
    }
}
