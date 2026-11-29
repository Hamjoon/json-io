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
    public void testAliasTypeName() {
        // Build a ReadOptions instance that knows the alias "SAMPLE" for Sample.class
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeName(Sample.class.getName(), "SAMPLE");
        ReadOptions options = builder.build();

        // JSON that uses the alias instead of the fully‑qualified class name
        String json = "{\"@type\":\"SAMPLE\",\"value\":\"testValue\"}";

        // Deserialize using the options that contain the alias mapping
        Object result = JsonIo.read(json, options);

        // Verify that the alias was correctly resolved to the Sample class
        assertTrue("Result should be an instance of Sample", result instanceof Sample);
        Sample sample = (Sample) result;
        assertEquals("The field 'value' should be populated from JSON", "testValue", sample.value);
    }
}
