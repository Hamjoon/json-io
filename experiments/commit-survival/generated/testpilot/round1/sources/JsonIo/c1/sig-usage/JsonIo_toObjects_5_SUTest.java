package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SUTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Employee {
        private String name;
        private int id;

        // Default constructor required by JsonIo for deserialization
        public Employee() { }

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }

        // Getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            return id == that.id && (name != null ? name.equals(that.name) : that.name == null);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + id;
            return result;
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to a JsonObject
        Employee original = new Employee("Alice", 42);
        JsonObject jsonObject = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // Act – deserialize the JsonObject back to an Employee instance
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        Employee deserialized = JsonIo.toObjects(jsonObject, readOptions, Employee.class);

        // Assert – the deserialized object should be equal (but not the same instance) as the original
        assertNotSame("Deserialized instance should be a new object", original, deserialized);
        assertEquals("Deserialized object should be equal to the original", original, deserialized);
        // Additional field‑level checks for clarity
        assertEquals("Name field should match", original.getName(), deserialized.getName());
        assertEquals("Id field should match", original.getId(), deserialized.getId());
    }
}
