package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringWriter;

/**
 * Tests the {@link JsonWriter#write(Object)} instance method.
 */
public class JsonWriter_write_10_SBTest {

    @Test
    public void testWrite() {
        // Arrange: a simple Integer value and a StringWriter to capture the JSON output.
        Integer value = 123;
        StringWriter out = new StringWriter();
        JsonWriter writer = new JsonWriter(out);

        // Act: write the value using the instance method.
        writer.write(value);   // write() internally calls flush(), so no explicit flush needed.

        // Assert: the output should be the JSON representation of the integer (no surrounding quotes).
        assertEquals("123", out.toString());
    }
}
