package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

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
    public void testWrite() {
        // Arrange: create a POJO instance
        Person p = new Person("Bob", 30);

        // Act: serialize the object using JsonWriter
        JsonWriter writer = new JsonWriter();
        writer.write(p);
        String json = writer.toString();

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
