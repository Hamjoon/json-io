package com.cedarsoftware.io;

import com.cedarsoftware.util.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.ReadOptions;
import com.cedarsoftware.util.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SDTest {

    /** Simple POJO used for the alias test. */
    public static class Sample {
        public int value;

        // No‑arg constructor required for deserialization
        public Sample() { }

        public Sample(int value) {
            this.value = value;
        }
    }

    @Test
    public void testAliasTypeName() {
        // JSON that uses the alias "Alias" instead of the fully‑qualified class name.
        String json = "{\"$type\":\"Alias\",\"value\":42}";

        // Build ReadOptions that map the alias "Alias" to the real class name.
        ReadOptions options = new ReadOptionsBuilder()
                .aliasTypeName(Sample.class.getName(), "Alias")
                .build();

        // Deserialize using the options that contain the alias mapping.
        Object result = JsonReader.read(json, options);

        // Verify that the deserialized object is of the expected type and has the expected state.
        assertTrue("Result should be an instance of Sample", result instanceof Sample);
        Sample sample = (Sample) result;
        assertEquals("Field 'value' should be populated from JSON", 42, sample.value);
    }
}
