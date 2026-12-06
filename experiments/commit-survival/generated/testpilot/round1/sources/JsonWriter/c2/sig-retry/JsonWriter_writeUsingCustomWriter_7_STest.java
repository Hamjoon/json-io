package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests for {@link JsonWriter#writeUsingCustomWriter(Object, boolean, Writer)}.
 */
public class JsonWriter_writeUsingCustomWriter_7_STest {

    /**
     * Verifies that {@code writeUsingCustomWriter} returns {@code true} and writes the
     * JSON produced by a {@link JsonValue} implementation, and that it returns {@code false}
     * for objects that do not provide a custom writer.
     */
    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // ---- custom object that extends JsonValue ----
        class CustomJson extends JsonValue {
            @Override
            public void writeJson(Writer writer) {
                try {
                    writer.write("{\"custom\":true}");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        CustomJson custom = new CustomJson();
        StringWriter customOut = new StringWriter();

        // JsonWriter instance (the method is non‑static)
        JsonWriter jsonWriter = new JsonWriter();

        // The method should recognise the custom writer, write the JSON and return true.
        boolean customResult = jsonWriter.writeUsingCustomWriter(custom, false, customOut);
        assertTrue("Expected writeUsingCustomWriter to return true for JsonValue implementation", customResult);
        assertEquals("Unexpected JSON output from custom writer", "{\"custom\":true}", customOut.toString());

        // ---- plain object without a custom writer ----
        String plain = "plain string";
        StringWriter plainOut = new StringWriter();

        // The method should not handle the object and must return false, leaving the writer untouched.
        boolean plainResult = jsonWriter.writeUsingCustomWriter(plain, false, plainOut);
        assertFalse("Expected writeUsingCustomWriter to return false for non‑custom objects", plainResult);
        assertEquals("Writer should remain empty when no custom writer is used", "", plainOut.toString());
    }
}
