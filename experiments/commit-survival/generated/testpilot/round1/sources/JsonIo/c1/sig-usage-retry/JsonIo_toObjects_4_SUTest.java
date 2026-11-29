package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SUTest {

    /** Simple POJO used for the round‑trip test. */
    public static class Employee {
        private String name;
        private int id;

        // Required no‑arg constructor for JsonIo
        public Employee() { }

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }

        // Getters / setters (JsonIo uses reflection, but they are handy for assertions)
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return id == employee.id && Objects.equals(name, employee.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, id);
        }

        @Override
        public String toString() {
            return "Employee{name='" + name + '\'' + ", id=" + id + '}';
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // Arrange – create a sample object and serialize it to JSON
        Employee original = new Employee("Alice", 42);
        // JsonIo.toJson requires a WriteOptions argument; use the default builder
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // Convert the JSON string to an InputStream as required by the API
        InputStream jsonStream = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Build default read options (no special features enabled)
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Act – deserialize the JSON back into an Employee instance
        Employee deserialized = JsonIo.toObjects(jsonStream, readOptions, Employee.class);

        // Assert – the deserialized object must be equal to the original
        assertEquals("Deserialized Employee should equal the original", original, deserialized);
        // Additional sanity checks
        assertEquals("Name should be preserved", original.getName(), deserialized.getName());
        assertEquals("Id should be preserved", original.getId(), deserialized.getId());
    }
}
