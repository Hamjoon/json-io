package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SDUTest {

    /** Simple POJO used for serialization. */
    public static class Person {
        private String name;
        private int age;

        public Person() { }               // needed for deserialization (not used here)
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // getters (json‑io uses reflection, but they are nice to have)
        public String getName() { return name; }
        public int getAge() { return age; }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange – create a simple object to serialize
        Person p = new Person("John", 30);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Act – serialize the object using JsonWriter
        JsonWriter writer = new JsonWriter(out);
        writer.write(p);                     // the method under test
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert – the JSON must contain the expected fields and type metadata
        assertThat("JSON output should contain the name field",
                json, Matchers.containsString("\"name\":\"John\""));
        assertThat("JSON output should contain the age field",
                json, Matchers.containsString("\"age\":30"));
        assertThat("JSON output should contain type information",
                json, Matchers.containsString("@type"));
        // Additionally, verify that the JSON is syntactically valid (starts/ends with braces)
        assertTrue("JSON should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json.trim().endsWith("}"));
    }
}
