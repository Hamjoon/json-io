package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonWriter_write_10_SBUTest {

    /** Simple POJO used for serialization */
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
        // Arrange – create a test object
        Person alice = new Person("Alice", 30);

        // Act – serialize the object with JsonWriter
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);          // JsonWriter requires an OutputStream
        writer.write(alice);                               // the method under test
        writer.flush();                                    // ensure all data is written
        String json = baos.toString(StandardCharsets.UTF_8.name()); // obtain the generated JSON

        // Assert – the JSON must contain the expected fields and type information
        // json‑io always adds a "@type" entry for non‑primitive objects
        assertNotNull("Resulting JSON should not be null", json);
        assertTrue("JSON should contain the name field", json.contains("\"name\":\"Alice\""));
        assertTrue("JSON should contain the age field", json.contains("\"age\":30"));
        assertTrue("JSON should contain the @type entry for the Person class",
                json.contains("\"@type\":\"" + Person.class.getName() + "\""));
    }
}
