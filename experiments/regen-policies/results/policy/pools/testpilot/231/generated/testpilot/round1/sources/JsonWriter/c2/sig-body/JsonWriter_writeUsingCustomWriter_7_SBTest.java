package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.io.Writer;

/**
 * Tests the {@code JsonWriter#writeUsingCustomWriter(Object, boolean, Writer)} method.
 */
public class JsonWriter_writeUsingCustomWriter_7_SBTest {

    /** Simple POJO that defines a custom JSON representation via @JsonValue. */
    public static class CustomSerialized {
        private final String payload;

        public CustomSerialized(String payload) {
            this.payload = payload;
        }

        @JsonValue
        public String asJson() {
            return payload;
        }
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange: create an instance whose JSON representation is defined by @JsonValue
        CustomSerialized obj = new CustomSerialized("custom-value");
        JsonWriter jsonWriter = new JsonWriter();               // default writer
        Writer out = new StringWriter();

        // Act: invoke the method under test
        boolean written = jsonWriter.writeUsingCustomWriter(obj, false, out);
        String json = out.toString();

        // Assert: the method reports success and the output matches the @JsonValue result
        assertTrue("writeUsingCustomWriter should return true when custom writer succeeds", written);
        assertEquals("The JSON output should be the string returned by the @JsonValue method",
                     "\"custom-value\"", json);
    }
}
