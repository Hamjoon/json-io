package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.util.io.JsonWriter;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_30_STest {

    // Simple enum used for the test
    private enum TestEnum { RED, GREEN, BLUE }

    @Test
    public void testWriteEnumsAsString() {
        // Build WriteOptions with the writeEnumsAsString flag enabled
        WriteOptions options = new WriteOptionsBuilder()
                                    .writeEnumsAsString()
                                    .build();

        // Serialize an enum value using the configured options
        String json = JsonWriter.objectToJson(TestEnum.RED, options);

        // When writeEnumsAsString() is active the enum should be rendered as a JSON string
        assertEquals("\"RED\"", json);
    }
}
