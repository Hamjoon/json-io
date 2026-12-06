package com.cedarsoftware.io;

import com.cedarsoftware.io.annotations.JsonValue;   // correct annotation import
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.StringWriter;

import static org.junit.Assert.*;

public class JsonWriter_writeUsingCustomWriter_7_SBTest {

    /**
     * Simple POJO that provides a custom JSON representation via a method annotated with @JsonValue.
     */
    public static class TestCustom {
        @JsonValue
        public String toJson() {
            return "hello";
        }
    }

    @Test
    public void testWriteUsingCustomWriter() {
        // Arrange
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream()); // JsonWriter needs an OutputStream
        StringWriter out = new StringWriter();
        TestCustom instance = new TestCustom();

        // Act
        boolean written = jsonWriter.writeUsingCustomWriter(instance, false, out);

        // Assert
        assertTrue("writeUsingCustomWriter should return true when successful", written);
        assertEquals("The custom writer should output the JSON string returned by the @JsonValue method",
                "\"hello\"", out.toString());
    }
}
