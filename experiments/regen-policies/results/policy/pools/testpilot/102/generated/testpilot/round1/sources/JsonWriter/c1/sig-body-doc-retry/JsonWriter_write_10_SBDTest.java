package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SBDTest {

    /** Simple POJO used for JSON serialization verification. */
    public static class Person {
        public String name;
        public int age;

        public Person() {} // default ctor for json-io

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // ---- Test writing a null value ----
        ByteArrayOutputStream nullBaos = new ByteArrayOutputStream();
        JsonWriter nullWriter = new JsonWriter(nullBaos);
        nullWriter.write(null);
        nullWriter.flush();
        String nullJson = nullBaos.toString(StandardCharsets.UTF_8.name()).trim();
        assertEquals("null", nullJson);

        // ---- Test writing a regular POJO ----
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        Person p = new Person("Alice", 30);
        writer.write(p);
        writer.flush();
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // json-io includes a @type field; we only assert the presence of the expected data.
        assertTrue("JSON should contain the name field", json.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain the age field", json.contains("\"age\":30"));
        // Ensure that the output is a JSON object (starts with '{' and ends with '}')
        String trimmed = json.trim();
        assertTrue("JSON should start with '{'", trimmed.startsWith("{"));
        assertTrue("JSON should end with '}'", trimmed.endsWith("}"));
    }
}
