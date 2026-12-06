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

public class JsonIo_toJava_4_SUTest {

    // Simple POJO used for the round‑trip test
    public static class Employee {
        public String name;
        public int age;

        // Default constructor required for deserialization
        public Employee() {}

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Equality helpers for assertions
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            return age == that.age && (name != null ? name.equals(that.name) : that.name == null);
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }
    }

    @Test
    public void testToJava() throws Exception {
        // Arrange – create a POJO and serialize it to JSON
        Employee original = new Employee("Alice", 30);
        WriteOptions writeOpts = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOpts);

        // Convert the JSON string to an InputStream as required by the API
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Act – read the JSON back into a Java object using the toJava overload that accepts ReadOptions
        ReadOptions readOpts = new ReadOptionsBuilder().build();
        Employee deserialized = JsonIo.toJava(in, readOpts, Employee.class);

        // Assert – the deserialized object should be equal to the original
        assertNotNull("Deserialized object must not be null", deserialized);
        assertEquals("Deserialized object must match the original", original, deserialized);
    }
}
