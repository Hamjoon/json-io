package com.cedarsoftware.io;

import com.cedarsoftware.util.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_28_STest {

    // Simple enum used for the test
    private enum Color { RED, GREEN, BLUE }

    @Test
    public void testWriteEnumsAsString() {
        // Build options that force enums to be written as their name (String)
        WriteOptions options = new WriteOptionsBuilder()
                                    .writeEnumsAsString()
                                    .build();

        // Serialize an enum value using the configured options
        String jsonWithOption = JsonWriter.objectToJson(Color.RED, options);

        // The JSON output must be the enum name surrounded by quotes
        assertEquals("\"RED\"", jsonWithOption);

        // Serialize the same enum value with default options (no writeEnumsAsString)
        String jsonDefault = JsonWriter.objectToJson(Color.RED);

        // The default representation should NOT be the same as the string representation
        // (json-io defaults to writing enums as their ordinal value)
        assertNotEquals("\"RED\"", jsonDefault);
    }
}
