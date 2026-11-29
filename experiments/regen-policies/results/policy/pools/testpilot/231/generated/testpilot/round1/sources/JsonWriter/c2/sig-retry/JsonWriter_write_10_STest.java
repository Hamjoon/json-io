package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.StringWriter;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_STest {

    // Simple POJO used for serialization testing
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() {
        // 1. Serialize a regular object and verify JSON content
        Person alice = new Person("Alice", 30);
        StringWriter sw = new StringWriter();
        JsonWriter writer = new JsonWriter(sw);
        writer.write(alice);
        String json = sw.toString();

        // json‑io adds a @type field by default; we only care that our fields appear correctly
        assertThat("JSON should contain the name field", json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat("JSON should contain the age field", json, Matchers.containsString("\"age\":30"));

        // 2. Serialize null and verify that the literal "null" is returned
        StringWriter swNull = new StringWriter();
        JsonWriter nullWriter = new JsonWriter(swNull);
        nullWriter.write(null);
        String nullJson = swNull.toString();
        assertEquals("Serializing null must produce the literal 'null'", "null", nullJson);
    }
}
