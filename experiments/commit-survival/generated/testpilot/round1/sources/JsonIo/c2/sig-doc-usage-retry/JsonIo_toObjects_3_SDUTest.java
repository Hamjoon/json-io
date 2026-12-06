package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Map;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SDUTest {

    // Simple POJO used for the test
    public static class Employee {
        private String name;
        private int age;

        // No‑arg constructor required for deserialization
        public Employee() { }

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee employee = (Employee) o;
            return age == employee.age && Objects.equals(name, employee.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }

        @Override
        public String toString() {
            return "Employee{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to JSON
        Employee original = new Employee("John Doe", 42);
        WriteOptions writeOptions = new WriteOptionsBuilder().build(); // default write options
        String json = JsonIo.toJson(original, writeOptions);

        // Act 1 – deserialize with a null ReadOptions and explicit root type
        Employee fromJson = JsonIo.toObjects(json, null, Employee.class);

        // Assert 1 – the deserialized object should be equal to the original
        assertEquals("Deserialized object should equal the original", original, fromJson);

        // Act 2 – deserialize with a non‑null ReadOptions (using default options)
        ReadOptions options = new ReadOptionsBuilder().build(); // default read options
        Employee fromJsonWithOptions = JsonIo.toObjects(json, options, Employee.class);

        // Assert 2 – still equal when options are supplied
        assertEquals("Deserialized object with options should equal the original", original, fromJsonWithOptions);

        // Act 3 – deserialize with a null root type, expecting a generic Map representation
        @SuppressWarnings("unchecked")
        Map<String, Object> asMap = JsonIo.toObjects(json, null, null);

        // Assert 3 – the map should contain the expected keys/values
        assertNotNull("Map result must not be null", asMap);
        assertEquals("Map should contain the name field", original.getName(), asMap.get("name"));
        // JsonIo stores numbers as Number; we compare via intValue()
        assertTrue("Map should contain the age field as a Number", asMap.get("age") instanceof Number);
        assertEquals("Map age value should match", original.getAge(),
                ((Number) asMap.get("age")).intValue());
    }
}
