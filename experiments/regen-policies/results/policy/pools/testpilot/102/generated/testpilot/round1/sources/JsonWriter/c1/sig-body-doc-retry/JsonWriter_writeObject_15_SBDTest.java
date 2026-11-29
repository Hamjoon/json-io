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
public class JsonWriter_writeObject_15_SBDTest {

    // Simple POJO used for serialization tests
    public static class Simple {
        public int x = 5;
        public String y = "test";
    }

    @Test
    public void testWriteObject() throws IOException {
        // -------------------------------------------------
        // 1) Normal mode: show type, include surrounding braces
        // -------------------------------------------------
        ByteArrayOutputStream baos1 = new ByteArrayOutputStream();
        JsonWriter writer1 = new JsonWriter(baos1);
        Simple obj = new Simple();

        writer1.writeObject(obj, true, false);
        String json1 = baos1.toString(StandardCharsets.UTF_8.name());

        // The output must start with '{' and end with '}'
        assertTrue("JSON should start with '{'", json1.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json1.trim().endsWith("}"));

        // It must contain the @type field with the fully‑qualified class name
        assertThat(json1, Matchers.containsString("@type"));
        assertThat(json1, Matchers.containsString(Simple.class.getName()));

        // It must contain the two public fields
        assertThat(json1, Matchers.containsString("\"x\":5"));
        assertThat(json1, Matchers.containsString("\"y\":\"test\""));

        // -------------------------------------------------
        // 2) Body‑only mode: no surrounding braces, no @type
        // -------------------------------------------------
        ByteArrayOutputStream baos2 = new ByteArrayOutputStream();
        JsonWriter writer2 = new JsonWriter(baos2);

        writer2.writeObject(obj, false, true);
        String json2 = baos2.toString(StandardCharsets.UTF_8.name());

        // No opening or closing brace should be present
        assertFalse("Body‑only JSON should not contain '{'", json2.contains("{"));
        assertFalse("Body‑only JSON should not contain '}'", json2.contains("}"));

        // No @type field should be emitted
        assertFalse("Body‑only JSON should not contain @type", json2.contains("@type"));

        // The fields must still be present
        assertThat(json2, Matchers.containsString("\"x\":5"));
        assertThat(json2, Matchers.containsString("\"y\":\"test\""));
    }
}
