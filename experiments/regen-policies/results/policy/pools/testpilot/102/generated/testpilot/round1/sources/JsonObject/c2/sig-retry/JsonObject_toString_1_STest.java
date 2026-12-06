package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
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
        // Arrange – create a JsonObject with a variety of value types
        JsonObject obj = new JsonObject();
        obj.put("int", 42);
        obj.put("string", "hello world");
        obj.put("bool", Boolean.FALSE);
        obj.put("null", null);
        obj.put("array", new int[]{1, 2, 3});

        // Act – obtain the JSON string representation
        String json = obj.toString();

        // Assert – the string must be a valid JSON object containing the expected fragments
        assertThat(json, Matchers.allOf(
                Matchers.startsWith("{"),
                Matchers.endsWith("}"),
                Matchers.containsString("\"int\":42"),
                Matchers.containsString("\"string\":\"hello world\""),
                Matchers.containsString("\"bool\":false"),
                Matchers.containsString("\"null\":null"),
                // The array is rendered as a JSON array
                Matchers.containsString("\"array\":[1,2,3]")
        ));

        // Additionally, verify that the string can be parsed back to an equivalent JsonObject
        JsonObject parsed = (JsonObject) JsonReader.jsonToJava(json);
        assertEquals(obj, parsed);
    }
}
