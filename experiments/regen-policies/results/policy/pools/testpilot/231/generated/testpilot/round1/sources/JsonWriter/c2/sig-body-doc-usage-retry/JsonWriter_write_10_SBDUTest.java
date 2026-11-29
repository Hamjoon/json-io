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

    /** Simple POJO used for serialization tests. */
    public static class Person {
        public String name;
        public int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a JsonWriter that writes to a byte array and a test object.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        Person p = new Person("Alice", 25);

        // Act: serialize the object.
        writer.write(p);
        writer.flush(); // ensure all data is written
        String json = new String(baos.toByteArray(), StandardCharsets.UTF_8);

        // Assert: the JSON contains the type information and the fields.
        assertThat("JSON should contain the @type discriminator", json,
                Matchers.containsString("@type"));
        assertThat("JSON should contain the name field", json,
                Matchers.containsString("\"name\":\"Alice\""));
        assertThat("JSON should contain the age field", json,
                Matchers.containsString("\"age\":25"));
    }
}
