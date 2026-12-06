package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.options.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_8_SBTest {

    /** Simple POJO used for serialization / deserialization testing */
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

        // Act – deserialize the JSON back to a Person instance using toObjects
        ReadOptions options = ReadOptions.builder().build();
        Person deserialized = JsonIo.toObjects(json, options, Person.class);

        // Assert – verify that the deserialized object matches the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name should be preserved", original.name, deserialized.name);
        assertEquals("Age should be preserved", original.age, deserialized.age);
        // Ensure a new instance was created (not the same reference)
        assertNotSame("Deserialized instance should be a different object", original, deserialized);
    }
}
