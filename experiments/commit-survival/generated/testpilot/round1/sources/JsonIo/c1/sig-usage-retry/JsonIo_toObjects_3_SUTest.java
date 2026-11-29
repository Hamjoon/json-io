package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SUTest {

    // Simple POJO used for serialization / deserialization
    public static class Employee {
        private String name;
        private int id;

        // Default constructor required for JsonIo deserialization
        public Employee() {
        }

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }

        // Getters / Setters (JsonIo uses reflection, but they help readability)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return id == employee.id && (name != null ? name.equals(employee.name) : employee.name == null);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + id;
            return result;
        }

        @Override
        public String toString() {
            return "Employee{name='" + name + "', id=" + id + '}';
        }
    }

    @Test
    public void testToObjects() {
        // Arrange: create a sample object and serialize it to JSON
        Employee original = new Employee("Alice", 42);
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Build default read options (no special features enabled)
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Act: deserialize the JSON back into an Employee instance
        Employee deserialized = JsonIo.toObjects(json, readOptions, Employee.class);

        // Assert: the deserialized object should be equal to the original
        assertNotNull("Deserialized object must not be null", deserialized);
        assertEquals("Deserialized object should equal the original", original, deserialized);
        // Additionally verify that the fields were correctly populated
        assertEquals("Name field mismatch", original.getName(), deserialized.getName());
        assertEquals("Id field mismatch", original.getId(), deserialized.getId());
    }
}
