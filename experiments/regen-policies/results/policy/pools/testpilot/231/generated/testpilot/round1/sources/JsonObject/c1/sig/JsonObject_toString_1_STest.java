package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonObject#toString()} method.
 */
public class JsonObject_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange: create a JsonObject with a variety of value types
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("int", 42);
        jsonObject.put("str", "hello");
        jsonObject.put("bool", true);
        jsonObject.put("nullVal", null);
        jsonObject.put("array", new int[]{1, 2, 3});

        // Act: obtain the JSON string representation
        String json = jsonObject.toString();

        // Assert: basic sanity checks
        assertNotNull("toString() must not return null", json);
        assertTrue("JSON string should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON string should end with '}'", json.trim().endsWith("}"));

        // Assert: the string contains the expected key/value fragments
        assertThat(json, Matchers.allOf(
                Matchers.containsString("\"int\":42"),
                Matchers.containsString("\"str\":\"hello\""),
                Matchers.containsString("\"bool\":true"),
                Matchers.containsString("\"nullVal\":null"),
                // The array may be rendered as a JSON array; we accept either format
                Matchers.anyOf(
                        Matchers.containsString("\"array\":[1,2,3]"),
                        Matchers.containsString("\"array\":[1, 2, 3]")
                )
        ));
    }
}
