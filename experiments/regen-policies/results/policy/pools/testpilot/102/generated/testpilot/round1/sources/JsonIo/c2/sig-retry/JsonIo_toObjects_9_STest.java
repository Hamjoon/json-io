package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link JsonIo#toObjects(java.io.InputStream, ReadOptions, Class)}.
 */
public class JsonIo_toObjects_9_STest {

    /** Simple POJO used for serialization / deserialization. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange: create an object and serialize it to JSON
        Person original = new Person("Alice", 30);
        // JsonIo.toJson produces a JSON string representation of the object
        String json = JsonIo.toJson(original);

        // Act: deserialize the JSON from an InputStream using toObjects
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // Use the default ReadOptions constructor (no builder in this version)
        ReadOptions options = new ReadOptions();
        Person deserialized = JsonIo.toObjects(in, options, Person.class);

        // Assert: the deserialized object matches the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name field should be preserved", original.name, deserialized.name);
        assertEquals("Age field should be preserved", original.age, deserialized.age);
    }
}
