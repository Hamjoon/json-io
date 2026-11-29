package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SBDUTest {

    /** Simple POJO used for serialization testing. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonWriter
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() {
        // Arrange: create a simple object to serialize
        Person p = new Person("Alice", 30);

        // Act: serialize the object using JsonWriter
        JsonWriter writer = new JsonWriter();   // default writer writes to an internal StringWriter
        writer.write(p);
        String json = writer.toString();

        // Assert: the JSON contains the expected fields and type information
        assertNotNull("Resulting JSON should not be null", json);
        // The json‑io library includes a @type entry by default
        assertThat(json, Matchers.allOf(
                Matchers.containsString("\"name\":\"Alice\""),
                Matchers.containsString("\"age\":30"),
                Matchers.containsString("\"@type\":\"" + Person.class.getName() + "\"")
        ));
    }
}
