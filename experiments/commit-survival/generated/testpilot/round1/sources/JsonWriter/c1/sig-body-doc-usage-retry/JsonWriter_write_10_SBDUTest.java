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
    public void testWrite() throws Exception {
        // Arrange: create a simple object to serialize
        Person p = new Person("Alice", 30);

        // Act: serialize the object using JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);   // JsonWriter needs an OutputStream
        writer.write(p);
        writer.flush(); // ensure all bytes are written
        String json = baos.toString(StandardCharsets.UTF_8.name());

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
