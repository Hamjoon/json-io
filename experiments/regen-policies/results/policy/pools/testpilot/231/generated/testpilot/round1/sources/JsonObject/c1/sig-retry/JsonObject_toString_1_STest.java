package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonObject#toString()} method.
 *
 * The {@code JsonObject} implementation has changed across library versions:
 * <ul>
 *   <li>Older versions inherit {@link java.util.LinkedHashMap}'s {@code toString()},
 *       producing a string like {@code {int=42, str=hello, ...}}.</li>
 *   <li>Newer versions override {@code toString()} to emit proper JSON,
 *       e.g. {@code {"int":42,"str":"hello",...}}.</li>
 * </ul>
 * This test is written to be tolerant of both representations.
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

        // Act: obtain the string representation
        String json = jsonObject.toString();

        // Assert: basic sanity checks
        assertNotNull("toString() must not return null", json);
        // The string may start with '{' (JSON) or with the class name (e.g. JsonObject{...)
        assertTrue("String should start with '{' or with the class name",
                json.trim().startsWith("{") || json.trim().startsWith("JsonObject{"));

        // Assert: the string contains the expected key/value fragments,
        // accepting both JSON style (colon) and map style (equals) representations.
        assertThat(json, Matchers.allOf(
                // int
                Matchers.anyOf(
                        Matchers.containsString("\"int\":42"),
                        Matchers.containsString("int=42")
                ),
                // str
                Matchers.anyOf(
                        Matchers.containsString("\"str\":\"hello\""),
                        Matchers.containsString("str=hello")
                ),
                // bool
                Matchers.anyOf(
                        Matchers.containsString("\"bool\":true"),
                        Matchers.containsString("bool=true")
                ),
                // null
                Matchers.anyOf(
                        Matchers.containsString("\"nullVal\":null"),
                        Matchers.containsString("nullVal=null")
                ),
                // array – accept several possible renderings
                Matchers.anyOf(
                        // proper JSON array
                        Matchers.containsString("\"array\":[1,2,3]"),
                        Matchers.containsString("\"array\":[1, 2, 3]"),
                        // map‑style array (uses java.util.Arrays.toString)
                        Matchers.containsString("array=[1, 2, 3]"),
                        // fallback for older JDKs where the array is printed as an object reference
                        Matchers.containsString("array=[I@")
                )
        ));
    }
}
