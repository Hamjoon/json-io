package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_STest {

    /** Simple POJO used for serialization */
    public static class Sample {
        public int value = 42;
    }

    @Test
    public void testShowTypeInfoNever() {
        // Build WriteOptions that never include type information
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.showTypeInfoNever().build();

        // Verify that the options object is not null
        assertNotNull("WriteOptions should not be null", options);

        // Serialize a sample object using the options and ensure no $type appears
        String json = JsonWriter.objectToJson(new Sample(), options);
        assertFalse("JSON output should not contain type information ($type)",
                json.contains("$type"));

        // Re‑apply the same setting and verify the behaviour is unchanged
        WriteOptions options2 = builder.showTypeInfoNever().build();
        String json2 = JsonWriter.objectToJson(new Sample(), options2);
        assertFalse("Re‑applying showTypeInfoNever should still omit $type",
                json2.contains("$type"));
    }
}
