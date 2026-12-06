package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SBUTest {

    // Simple POJO used for the round‑trip test
    public static class Employee {
        public String name;
        public int id;

        // No‑arg constructor required for deserialization
        public Employee() {}

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create an object and turn it into JSON
        Employee original = new Employee("Alice", 42);
        // JsonIo now requires a WriteOptions instance; use the default options
        String json = JsonIo.toJson(original, WriteOptions.defaultWriteOptions());

        // Act – deserialize the JSON back into an Employee instance
        Employee deserialized = JsonIo.toObjects(json, null, Employee.class);

        // Assert – the deserialized object must have the same state as the original
        assertNotNull("Deserialized object should not be null", deserialized);
        assertEquals("Name field should be preserved", original.name, deserialized.name);
        assertEquals("Id field should be preserved", original.id, deserialized.id);
    }
}
