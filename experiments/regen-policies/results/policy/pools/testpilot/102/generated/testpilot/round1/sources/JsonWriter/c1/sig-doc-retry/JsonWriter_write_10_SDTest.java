package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SDTest {

    /** Simple POJO used for JSON serialization. */
    public static class Person {
        public String name;
        public int age;

        public Person() { }                     // needed for reflection
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a POJO instance
        Person p = new Person("Bob", 30);

        // Act: serialize the object using JsonWriter
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(p);
        // Ensure all data is flushed to the underlying stream
        writer.flush();

        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the JSON contains the expected fields and values.
        // JsonWriter adds type metadata by default, so we only check for the
        // presence of the field/value pairs rather than an exact string match.
        assertThat(json, Matchers.containsString("\"name\":\"Bob\""));
        assertThat(json, Matchers.containsString("\"age\":30"));
        // Also ensure that the output is a non‑empty JSON object.
        assertTrue("Resulting JSON should start with '{' and end with '}'",
                   json.trim().startsWith("{") && json.trim().endsWith("}"));
    }
}
