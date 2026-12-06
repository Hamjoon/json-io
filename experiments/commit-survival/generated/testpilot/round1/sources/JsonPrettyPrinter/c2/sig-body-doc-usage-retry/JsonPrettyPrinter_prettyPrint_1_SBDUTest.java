package com.cedarsoftware.io.prettyprint;

import com.cedarsoftware.io.prettyprint.JsonPrettyPrinter;
import com.cedarsoftware.util.io.JsonReader;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonPrettyPrinter_prettyPrint_1_SBDUTest {

    @Test
    public void testPrettyPrint() {
        // null input should return null
        assertNull(JsonPrettyPrinter.prettyPrint(null));

        // empty string should be returned unchanged
        assertEquals("", JsonPrettyPrinter.prettyPrint(""));

        // primitive values should be returned trimmed
        assertEquals("123", JsonPrettyPrinter.prettyPrint(" 123 "));
        assertEquals("true", JsonPrettyPrinter.prettyPrint("true"));
        assertEquals("\"hello\"", JsonPrettyPrinter.prettyPrint("  \"hello\"  "));

        // a typical JSON object with nested array
        String compact = "{\"name\":\"John\",\"age\":30,\"cars\":[\"Ford\",\"BMW\",\"Fiat\"]}";
        String expected = "{\n" +
                "    \"name\":\"John\",\n" +
                "    \"age\":30,\n" +
                "    \"cars\":[\n" +
                "        \"Ford\",\n" +
                "        \"BMW\",\n" +
                "        \"Fiat\"\n" +
                "    ]\n" +
                "}";

        // Compare the logical JSON structures rather than exact whitespace
        Object expectedObj = JsonReader.jsonToJava(expected);
        Object actualObj = JsonReader.jsonToJava(JsonPrettyPrinter.prettyPrint(compact));
        assertEquals(expectedObj, actualObj);

        // JSON containing escaped quotes inside a string
        String compactEscaped = "{\"text\":\"He said \\\"Hello\\\"\"}";
        String expectedEscaped = "{\n" +
                "    \"text\":\"He said \\\"Hello\\\"\"\n" +
                "}";

        Object expectedEscapedObj = JsonReader.jsonToJava(expectedEscaped);
        Object actualEscapedObj = JsonReader.jsonToJava(JsonPrettyPrinter.prettyPrint(compactEscaped));
        assertEquals(expectedEscapedObj, actualEscapedObj);
    }
}
