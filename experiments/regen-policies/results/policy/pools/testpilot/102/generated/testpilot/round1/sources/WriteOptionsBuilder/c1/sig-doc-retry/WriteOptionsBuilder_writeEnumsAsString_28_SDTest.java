package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_28_SDTest {

    private enum SampleEnum { ONE, TWO }

    @Test
    public void testWriteEnumsAsString() {
        // Build options with the writeEnumsAsString flag explicitly set
        WriteOptionsBuilder builder = new WriteOptionsBuilder().writeEnumsAsString();
        WriteOptions options = builder.build();

        // Serialize an enum value using the configured options
        // JsonWriter uses the method `toJson` for serialization with WriteOptions
        String json = JsonWriter.toJson(SampleEnum.ONE, options);

        // The JSON output must be the enum name as a JSON string
        assertEquals("\"ONE\"", json);
    }
}
