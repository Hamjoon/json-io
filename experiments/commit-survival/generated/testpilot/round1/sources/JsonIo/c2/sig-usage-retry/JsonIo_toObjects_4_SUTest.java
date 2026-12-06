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

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SUTest {

    // Simple POJO used for the round‑trip test
    public static class Employee {
        private String name;
        private int id;

        // Default constructor required for JsonIo deserialization
        public Employee() { }

        public Employee(String name, int id) {
            this.name = name;
            this.id = id;
        }

        // Getters / setters (used by JsonIo)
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
    public void testToObjects() throws Exception {
        // Arrange – create an object and serialize it to JSON
        Employee original = new Employee("Alice", 123);
        WriteOptions writeOptions = new WriteOptionsBuilder().build();   // JsonIo now requires WriteOptions
        String json = JsonIo.toJson(original, writeOptions);

        // Convert the JSON string to an InputStream as required by the API
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Build default read options (could also pass null)
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // Act – deserialize from the InputStream
        Employee deserialized = JsonIo.toObjects(in, readOptions, Employee.class);

        // Assert – the deserialized object should be equal to the original
        assertNotNull("Deserialized object must not be null", deserialized);
        assertEquals("Deserialized object must equal the original", original, deserialized);
        // Ensure a new instance was created (not the same reference)
        assertNotSame("Deserialized object should be a different instance", original, deserialized);
    }
}
