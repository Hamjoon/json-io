package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the JsonWriter#write(Object) method.
 */
public class JsonWriter_write_10_SBTest {

    // Simple POJO used for serialization testing
    public static class Person {
        public String name;
        public int age;

        public Person() {} // default constructor for JsonIo

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() {
        // Arrange: create a simple object to serialize
        Person p = new Person("John Doe", 42);

        // Act: write the object using JsonWriter
        JsonWriter writer = new JsonWriter();
        writer.write(p);
        String json = writer.toString();

        // Assert: the resulting JSON contains the expected fields and values
        assertNotNull("JSON output should not be null", json);
        // The JSON should be an object with "name" and "age" properties
        assertThat(json, Matchers.allOf(
                Matchers.containsString("\"name\":\"John Doe\""),
                Matchers.containsString("\"age\":42")
        ));

        // Additionally, ensure that the JSON starts and ends with braces
        assertTrue("JSON should start with '{'", json.trim().startsWith("{"));
        assertTrue("JSON should end with '}'", json.trim().endsWith("}"));
    }
}
