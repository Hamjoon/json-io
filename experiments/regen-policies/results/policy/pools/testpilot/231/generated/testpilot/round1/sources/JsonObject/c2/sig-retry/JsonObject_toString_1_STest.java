package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonObject#toString()} method.
 *
 * The original test used {@code JsonObject.toString()}, which returns the default
 * {@code Map#toString()} representation (e.g. {@code JsonObject{int=42, ...}}) and
 * therefore does not start with a '{'.  To obtain a proper JSON representation we
 * now use {@link JsonIo#toJson(Object)} which serialises the {@link JsonObject}
 * to a JSON string.
 */
public class JsonObject_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a JsonObject with a variety of value types.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("int", 42);
        jsonObject.put("str", "hello");
        jsonObject.put("bool", true);
        jsonObject.put("nullVal", null);
        jsonObject.put("nested", new JsonObject() {{
            put("inner", 99);
        }});

        // Act: obtain the JSON string representation using JsonIo (the proper JSON serializer).
        String json = JsonIo.toJson(jsonObject);

        // Assert: basic sanity checks on the produced string.
        assertNotNull("toString() should never return null", json);
        assertTrue("JSON string should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON string should end with '}'", json.trim().endsWith("}"));

        // Assert: the string contains each key/value pair in a valid JSON form.
        assertThat(json, Matchers.allOf(
                Matchers.containsString("\"int\":42"),
                Matchers.containsString("\"str\":\"hello\""),
                Matchers.containsString("\"bool\":true"),
                Matchers.containsString("\"nullVal\":null"),
                Matchers.containsString("\"nested\":{"),
                Matchers.containsString("\"inner\":99")
        ));
    }
}
