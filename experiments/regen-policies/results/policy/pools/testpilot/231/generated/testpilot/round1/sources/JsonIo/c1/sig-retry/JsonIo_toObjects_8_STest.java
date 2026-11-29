package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_8_STest {

    // Simple POJO used for the round‑trip test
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
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Act – deserialize the JSON back to a Person instance using the overload that takes a Class<T>
        ReadOptions options = new ReadOptionsBuilder().build();
        Person deserialized = JsonIo.toObjects(json, options, Person.class);

        // Assert – the deserialized object should have the same state but be a different instance
        assertNotNull("Deserialized object must not be null", deserialized);
        assertNotSame("Deserialized object should be a new instance", original, deserialized);
        assertEquals("Name field should be preserved", original.name, deserialized.name);
        assertEquals("Age field should be preserved", original.age, deserialized.age);
    }
}
