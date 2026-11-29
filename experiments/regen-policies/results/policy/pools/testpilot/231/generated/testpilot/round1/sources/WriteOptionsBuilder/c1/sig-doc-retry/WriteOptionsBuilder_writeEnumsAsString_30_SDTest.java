package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code writeEnumsAsString()} option on {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_writeEnumsAsString_30_SDTest {

    private enum SampleEnum { ONE, TWO }

    @Test
    public void testWriteEnumsAsString() {
        // Arrange – create a builder that is configured to write enums as strings
        WriteOptions options = new WriteOptionsBuilder()
                .writeEnumsAsString()
                .build();

        // Act – serialize an enum value using the configured options
        String json = JsonWriter.objectToJson(SampleEnum.ONE, options);

        // Assert – the resulting JSON must be the enum name as a JSON string,
        // i.e. exactly "\"ONE\"" (or a JSON string containing ONE).
        // The exact format may vary (extra whitespace, etc.), so we check that
        // the JSON contains the quoted enum name.
        assertTrue("Enum should be written as a JSON string when writeEnumsAsString() is enabled",
                json != null && json.contains("\"ONE\""));
    }
}
