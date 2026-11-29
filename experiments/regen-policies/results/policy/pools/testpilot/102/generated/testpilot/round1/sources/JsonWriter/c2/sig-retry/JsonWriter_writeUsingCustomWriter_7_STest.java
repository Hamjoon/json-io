package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_STest {

    // A simple class that provides a custom JSON representation via the JsonValue interface
    public static class MyCustom implements JsonValue {
        @Override
        public Object toJsonValue() {
            return "custom";
        }
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange
        // JsonWriter does not have a no‑arg constructor; use the constructor that accepts an OutputStream.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());
        MyCustom instance = new MyCustom();
        Writer output = new StringWriter();

        // Act
        boolean usedCustomWriter = jsonWriter.writeUsingCustomWriter(instance, false, output);
        String json = output.toString();

        // Assert
        assertTrue("The method should report that a custom writer was used", usedCustomWriter);
        // The JsonValue implementation returns a plain string, which JsonWriter should serialize as a JSON string.
        assertEquals("The JSON output should be the quoted string returned by JsonValue", "\"custom\"", json);
    }
}
