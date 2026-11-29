package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;   // <-- added import
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_8_STest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Ada Lovelace", 36);
        // JsonIo requires a WriteOptions instance; use the default builder
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // Act – deserialize the JSON back to a Person instance
        ReadOptions options = new ReadOptionsBuilder().build();
        Person deserialized = JsonIo.toObjects(json, options, Person.class);

        // Assert – the deserialized object must match the original values
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name field should be preserved", original.name, deserialized.name);
        assertEquals("Age field should be preserved", original.age, deserialized.age);
    }
}
