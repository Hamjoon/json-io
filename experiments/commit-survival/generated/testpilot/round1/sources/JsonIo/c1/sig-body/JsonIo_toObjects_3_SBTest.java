package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SBTest {

    // Simple POJO used for serialization / deserialization testing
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
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original);

        // Act – deserialize the JSON back to a Person instance
        Person deserialized = JsonIo.toObjects(json, ReadOptions.builder().build(), Person.class);

        // Assert – the deserialized object should match the original
        assertNotNull("Deserialized object must not be null", deserialized);
        assertEquals("Name field should be preserved", original.name, deserialized.name);
        assertEquals("Age field should be preserved", original.age, deserialized.age);

        // Additional check: passing a null JSON string should result in null (empty string handling)
        Person nullResult = JsonIo.toObjects(null, ReadOptions.builder().build(), Person.class);
        assertNull("Deserializing a null/empty JSON should return null", nullResult);
    }
}
