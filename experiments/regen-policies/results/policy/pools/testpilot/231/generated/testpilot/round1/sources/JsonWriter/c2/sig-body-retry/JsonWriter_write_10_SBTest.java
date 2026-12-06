package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonWriter#write(Object)}.
 */
public class JsonWriter_write_10_SBTest {

    /** Simple POJO used for serialization testing. */
    public static class Person {
        public String name;
        public int age;

        public Person() { }                     // needed for deserialization (not used here)
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a writer that writes to a byte array and a test object
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        Person p = new Person("Alice", 30);

        // Act: serialize the object
        writer.write(p);
        writer.flush(); // ensure all data is written
        String json = baos.toString(StandardCharsets.UTF_8.name());

        // Assert: JSON contains type information and the field values
        assertThat("JSON should contain the @type metadata", json, Matchers.containsString("@type"));
        assertThat("JSON should contain the name field value", json, Matchers.containsString("Alice"));
        assertThat("JSON should contain the age field value", json, Matchers.containsString("30"));
        // Also ensure the fully‑qualified class name appears (type alias default)
        assertThat("JSON should contain the fully‑qualified class name",
                json, Matchers.containsString(Person.class.getName()));
    }
}
