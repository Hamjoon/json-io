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
    public void testWrite() {
        // Arrange: create a JsonWriter and a test object.
        JsonWriter writer = new JsonWriter();
        Person p = new Person("Alice", 25);

        // Act: serialize the object.
        writer.write(p);
        String json = writer.toString();

        // Assert: the JSON contains the type information and the fields.
        assertThat("JSON should contain the @type discriminator", json,
                Matchers.containsString("@type"));
        assertThat("JSON should contain the name field", json,
                Matchers.containsString("\"name\":\"Alice\""));
        assertThat("JSON should contain the age field", json,
                Matchers.containsString("\"age\":25"));
    }
}
