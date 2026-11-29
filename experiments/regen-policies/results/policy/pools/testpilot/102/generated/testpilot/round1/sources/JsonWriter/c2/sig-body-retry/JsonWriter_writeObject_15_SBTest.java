package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#writeObject(Object, boolean, boolean)}.
 */
public class JsonWriter_writeObject_15_SBTest {

    /** Simple POJO used for serialization. */
    public static class Simple {
        public int x = 42;
        public String y = "hello";

        public Simple() {}
    }

    @Test
    public void testWriteObject() throws IOException {
        // Arrange – a writer that captures the JSON output
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        Simple bean = new Simple();

        // Act – serialize the bean with type information and a full object (not body‑only)
        writer.writeObject(bean, true, false);
        writer.flush();                     // ensure all data is written
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert – the JSON must contain the type marker, the fields and proper braces
        assertThat("JSON should start with an opening brace", json, Matchers.startsWith("{"));
        assertThat("JSON should end with a closing brace", json, Matchers.endsWith("}"));

        // The type field is written as "@type":"full.class.Name"
        String expectedType = "\"@type\":\"" + Simple.class.getName() + "\"";
        assertThat("JSON should contain the type information", json, Matchers.containsString(expectedType));

        // The fields must be present with their values
        assertThat("JSON should contain field x with value 42", json, Matchers.containsString("\"x\":42"));
        assertThat("JSON should contain field y with value \"hello\"", json, Matchers.containsString("\"y\":\"hello\""));
    }
}
