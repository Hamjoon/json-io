package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_9_SBDTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange – create an object and serialize it to JSON
        Person original = new Person("Alice", 30);
        // JsonIo provides a toJson(...) method for obtaining a JSON string representation
        String json = JsonIo.toJson(original);                     // default write options
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – deserialize using the legacy toObjects method (null ReadOptions = defaults)
        Person deserialized = JsonIo.toObjects(in, (ReadOptions) null, Person.class);

        // Assert – the deserialized object matches the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name field should be preserved", original.name, deserialized.name);
        assertEquals("Age field should be preserved", original.age, deserialized.age);
    }
}
