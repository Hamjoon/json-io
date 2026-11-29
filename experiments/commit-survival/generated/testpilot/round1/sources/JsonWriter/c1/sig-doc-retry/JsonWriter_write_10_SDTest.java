package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SDTest {

    /**
     * Verify that {@link JsonWriter#write(Object)} correctly serialises an object that extends
     * {@link JsonValue}. The {@code toJson()} method of the object should be used as the source
     * for the JSON output.
     */
    @Test
    public void testWrite() {
        // Arrange – a simple object that extends JsonValue.
        class SimpleJson extends JsonValue {
            @Override
            public Object toJson() {
                // The writer should serialise this String as a JSON string.
                return "custom";
            }
        }

        SimpleJson obj = new SimpleJson();

        // Act – write the object to JSON.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(obj);
        String json = out.toString(StandardCharsets.UTF_8);

        // Assert – the output must be the JSON representation of the string returned by toJson().
        // A JSON string is quoted, therefore we expect "\"custom\"".
        assertEquals("\"custom\"", json);
    }
}
