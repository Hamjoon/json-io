package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_SBUTest {

    // Simple POJO used for the round‑trip test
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
    public void testToJava() {
        // Arrange – create a POJO and serialize it to JSON (including type metadata)
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // Act – deserialize the JSON back to a Person using the overload that takes ReadOptions
        Person deserialized = JsonIo
                .toJava(json, new ReadOptionsBuilder().build())
                .asClass(Person.class);

        // Assert – the resulting object should be equal to the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name should be preserved", original.name, deserialized.name);
        assertEquals("Age should be preserved", original.age, deserialized.age);
    }
}
