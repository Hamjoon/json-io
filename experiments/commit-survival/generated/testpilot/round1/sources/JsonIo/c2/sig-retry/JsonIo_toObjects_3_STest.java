package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_3_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange: create a Person instance and serialize it to JSON
        Person original = new Person("Alice", 30);
        // JsonIo.toJson requires a WriteOptions argument in this version of the library
        String json = JsonIo.toJson(original, (WriteOptions) null);

        // Act: deserialize the JSON back into a Person using the toObjects method
        Person deserialized = JsonIo.toObjects(json, null, Person.class);

        // Assert: verify that the deserialized object matches the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name should be preserved after round‑trip", original.name, deserialized.name);
        assertEquals("Age should be preserved after round‑trip", original.age, deserialized.age);
    }
}
