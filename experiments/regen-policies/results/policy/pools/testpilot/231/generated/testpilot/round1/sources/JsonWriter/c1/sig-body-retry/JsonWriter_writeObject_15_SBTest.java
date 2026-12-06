package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBTest {

    /** Simple POJO used for serialization tests. */
    public static class Simple {
        public int x = 5;
        public String y = "test";
    }

    @Test
    public void testWriteObject() throws IOException {
        // ------------------------------------------------------------
        // 1) Normal mode: showType = true, bodyOnly = false
        // ------------------------------------------------------------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        Simple obj = new Simple();

        writer1.writeObject(obj, true, false);
        String json1 = baos1.toString(StandardCharsets.UTF_8.name());

        // The output must be a JSON object (starts with '{' and ends with '}')
        assertThat(json1, Matchers.startsWith("{"));
        assertThat(json1, Matchers.endsWith("}"));

        // The type information must be present
        String expectedType = "\"class\":\"" + Simple.class.getName() + "\"";
        assertThat(json1, Matchers.containsString(expectedType));

        // The fields must be present
        assertThat(json1, Matchers.containsString("\"x\":5"));
        assertThat(json1, Matchers.containsString("\"y\":\"test\""));

        // ------------------------------------------------------------
        // 2) Body‑only mode: showType = true, bodyOnly = true
        // ------------------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);

        writer2.writeObject(obj, true, true);
        String json2 = baos2.toString(StandardCharsets.UTF_8.name());

        // No surrounding braces should be written
        assertFalse("Body‑only output should not start with '{'", json2.startsWith("{"));
        assertFalse("Body‑only output should not end with '}'", json2.endsWith("}"));

        // Type information must NOT be written in body‑only mode
        assertThat(json2, Matchers.not(Matchers.containsString(expectedType)));

        // The fields must still be present
        assertThat(json2, Matchers.containsString("\"x\":5"));
        assertThat(json2, Matchers.containsString("\"y\":\"test\""));
    }
}
