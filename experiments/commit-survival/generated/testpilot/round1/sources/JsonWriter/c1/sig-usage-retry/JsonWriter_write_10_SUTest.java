package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link JsonWriter#write(Object)} method.
 */
public class JsonWriter_write_10_SUTest {

    /** Simple POJO used for serialization testing. */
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
        // Arrange: create a test object
        Person p = new Person("John", 30);

        // Act: serialize the object to JSON using an instance of JsonWriter
        JsonWriter writer = new JsonWriter();
        writer.write(p);
        String json = writer.toString();

        // Assert: the JSON contains the expected fields and type information
        assertNotNull("JsonWriter.write returned null", json);
        assertThat("JSON should contain the @type entry for Person",
                json, containsString("@type"));
        assertThat("JSON should contain the fully‑qualified class name",
                json, containsString(Person.class.getName()));
        assertThat("JSON should contain the name field",
                json, containsString("\"name\":\"John\""));
        assertThat("JSON should contain the age field",
                json, containsString("\"age\":30"));
    }
}
