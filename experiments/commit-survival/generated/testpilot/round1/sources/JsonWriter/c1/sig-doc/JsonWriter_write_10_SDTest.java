package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SDTest {

    /**
     * Verify that {@link JsonWriter#write(Object)} correctly serialises an object that implements
     * {@link JsonValue}. The {@code toJson()} method of the object should be used as the source
     * for the JSON output.
     */
    @Test
    public void testWrite() {
        // Arrange – a simple object that implements JsonValue.
        class SimpleJson implements JsonValue {
            @Override
            public Object toJson() {
                // The writer should serialise this String as a JSON string.
                return "custom";
            }
        }

        SimpleJson obj = new SimpleJson();

        // Act – write the object to JSON.
        JsonWriter writer = new JsonWriter();
        writer.write(obj);
        String json = writer.toString();

        // Assert – the output must be the JSON representation of the string returned by toJson().
        // A JSON string is quoted, therefore we expect "\"custom\"".
        assertEquals("\"custom\"", json);
    }
}
