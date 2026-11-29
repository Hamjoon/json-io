package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_STest {

    // A simple class that provides a custom JSON representation via @JsonValue
    public static class MyCustom {
        @JsonValue
        public String toJson() {
            return "custom";
        }
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // Arrange
        JsonWriter jsonWriter = new JsonWriter();
        MyCustom instance = new MyCustom();
        Writer output = new StringWriter();

        // Act
        boolean usedCustomWriter = jsonWriter.writeUsingCustomWriter(instance, false, output);
        String json = output.toString();

        // Assert
        assertTrue("The method should report that a custom writer was used", usedCustomWriter);
        // The @JsonValue method returns a plain string, which JsonWriter should serialize as a JSON string.
        assertEquals("The JSON output should be the quoted string returned by @JsonValue", "\"custom\"", json);
    }
}
