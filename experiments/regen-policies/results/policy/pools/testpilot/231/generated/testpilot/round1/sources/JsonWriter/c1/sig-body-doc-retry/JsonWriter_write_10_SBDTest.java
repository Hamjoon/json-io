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
public class JsonWriter_write_10_SBDTest {

    /** Simple POJO used for serialization. */
    public static class Person {
        public String name;
        public int age;

        public Person() { } // default ctor for json-io
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Arrange: a simple object to serialize
        Person p = new Person("Alice", 30);

        // JsonWriter writes to a java.io.OutputStream; we capture the output with a ByteArrayOutputStream
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);

        // Act: serialize the object
        writer.write(p);
        writer.flush(); // ensure all data is written

        // Retrieve the JSON string
        String json = out.toString(StandardCharsets.UTF_8.name());

        // Assert: the JSON contains the type information (the default behavior is to show type)
        // The exact type name includes the full class name; we just verify the presence of "@type"
        assertThat("JSON output should contain type metadata", json, Matchers.containsString("@type"));

        // Additionally, verify that the fields are correctly serialized
        assertThat(json, Matchers.containsString("\"name\":\"Alice\""));
        assertThat(json, Matchers.containsString("\"age\":30"));
    }
}
