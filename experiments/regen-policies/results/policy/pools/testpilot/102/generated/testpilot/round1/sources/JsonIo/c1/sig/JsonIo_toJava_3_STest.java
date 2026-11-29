package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toJava_3_STest {

    // Simple POJO used for the round‑trip test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonIo deserialization
        public Person() {}

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJava() {
        // Arrange – create a POJO and serialize it to JSON
        Person original = new Person("Alice", 30);
        String json = JsonIo.toJson(original);

        // Act – deserialize using a freshly built ReadOptions instance
        ReadOptions options = ReadOptions.builder().build();
        Object result = JsonIo.toJava(json, options);

        // Assert – the result should be a Person with the same state
        assertTrue("Deserialized object should be a Person", result instanceof Person);
        Person deserialized = (Person) result;
        assertEquals("Name should be preserved after round‑trip", original.name, deserialized.name);
        assertEquals("Age should be preserved after round‑trip", original.age, deserialized.age);
    }
}
