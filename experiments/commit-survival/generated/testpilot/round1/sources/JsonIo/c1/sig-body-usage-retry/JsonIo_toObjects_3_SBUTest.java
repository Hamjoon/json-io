package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SBUTest {

    /** Simple POJO used for serialization / deserialization tests. */
    public static class Employee {
        public String name;
        public int id;

        // No‑arg constructor required for JsonIo deserialization
        public Employee() {}

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            return this.id == that.id &&
                   ((this.name == null && that.name == null) ||
                    (this.name != null && this.name.equals(that.name)));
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
        // Arrange – create a POJO and turn it into JSON
        Employee original = new Employee("Alice", 42);
        // JsonIo.toJson requires a WriteOptions argument; passing null uses defaults
        String json = JsonIo.toJson(original, null);

        // Act – deserialize the JSON back into an Employee instance
        Employee deserialized = JsonIo.toObjects(json, null, Employee.class);

        // Assert – the deserialized object should be equal to the original
        assertNotNull("Deserialized object must not be null", deserialized);
        assertEquals("Deserialized object must match the original", original, deserialized);
        // Additionally verify individual fields for clarity
        assertEquals("Name field should be preserved", original.name, deserialized.name);
        assertEquals("Id field should be preserved", original.id, deserialized.id);
    }
}
