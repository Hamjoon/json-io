package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_write_10_SBDTest {

    /** Simple POJO used for serialization testing. */
    static class Person {
        public String name;
        public int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testWrite() throws Exception {
        // Serialize a regular object and verify its JSON representation.
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        Person p = new Person("Alice", 30);
        writer.write(p);
        String json = out.toString(StandardCharsets.UTF_8.name());

        assertNotNull("JSON output should not be null", json);
        assertThat("JSON should contain the name field",
                json, containsString("\"name\":\"Alice\""));
        assertThat("JSON should contain the age field",
                json, containsString("\"age\":30"));

        // Serialize a null reference and verify that the literal "null" is emitted.
        ByteArrayOutputStream nullOut = new ByteArrayOutputStream();
        JsonWriter nullWriter = new JsonWriter(nullOut);
        nullWriter.write(null);
        String nullJson = nullOut.toString(StandardCharsets.UTF_8.name()).trim();
        assertEquals("null", nullJson);
    }
}
