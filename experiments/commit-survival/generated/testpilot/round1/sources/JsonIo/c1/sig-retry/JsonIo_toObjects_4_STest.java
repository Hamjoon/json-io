package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_STest {

    // Simple POJO used for serialization / deserialization
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonIo
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange: create a Person instance and serialize it to JSON
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original, WriteOptions.defaultWriteOptions());

        // Act: deserialize the JSON back into a Person object using the InputStream overload
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        Person deserialized = JsonIo.toObjects(in, Person.class);

        // Assert: the deserialized object matches the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name should be preserved", original.name, deserialized.name);
        assertEquals("Age should be preserved", original.age, deserialized.age);
    }
}
