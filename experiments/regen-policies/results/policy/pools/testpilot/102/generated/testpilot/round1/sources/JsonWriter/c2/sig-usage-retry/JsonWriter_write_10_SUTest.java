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
public class JsonWriter_write_10_SUTest {

    /** Simple POJO used for serialization testing. */
    public static class Person {
        private final String name;
        private final int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a test object
        Person p = new Person("Bob", 25);

        // Act: serialize the object using JsonWriter into a byte array
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(p);
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the JSON string is not null and contains the expected fields and type metadata
        assertNotNull("JsonWriter.write returned null", json);
        assertThat(json, Matchers.allOf(
                Matchers.containsString("\"name\":\"Bob\""),
                Matchers.containsString("\"age\":25"),
                Matchers.containsString("\"@type\":\"" + Person.class.getName() + "\"")
        ));
    }
}
