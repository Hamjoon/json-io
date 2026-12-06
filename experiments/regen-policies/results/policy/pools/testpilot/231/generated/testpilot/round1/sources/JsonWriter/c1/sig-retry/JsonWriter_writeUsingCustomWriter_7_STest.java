package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_STest {

    /**
     * Verify that {@link JsonWriter#writeUsingCustomWriter(Object, boolean, Writer)} correctly
     * detects a {@link JsonValue} implementation, delegates to its {@code writeJson} method,
     * writes the expected JSON to the supplied {@link Writer}, and returns {@code true}
     * to indicate that a custom writer was used.
     */
    @Test
    public void testWriteUsingCustomWriter() throws IOException {
        // Arrange: a simple JsonValue implementation that writes a known JSON fragment.
        class SimpleJsonValue extends JsonValue {
            @Override
            public void writeJson(JsonWriter writer) throws IOException {
                // Use the JsonWriter's low‑level write method to emit raw JSON.
                writer.write("{\"custom\":true}");
            }
        }

        SimpleJsonValue value = new SimpleJsonValue();
        Writer out = new StringWriter();

        // JsonWriter does not have a no‑arg constructor; provide a dummy OutputStream.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        // Act: invoke the method under test.
        boolean usedCustomWriter = jsonWriter.writeUsingCustomWriter(value, false, out);

        // Assert: the method should report that a custom writer was used.
        assertTrue("Expected writeUsingCustomWriter to return true for JsonValue objects", usedCustomWriter);

        // And the output should contain exactly the JSON emitted by SimpleJsonValue.
        assertEquals("{\"custom\":true}", out.toString());
    }
}
