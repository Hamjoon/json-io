package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SBUTest {

    @Test
    public void testToObjects() {
        // Arrange – create a POJO and serialize it to JSON
        Employee original = new Employee(123, "John Doe", Arrays.asList("Java", "JSON"));
        String json = JsonIo.toJson(original, new WriteOptionsBuilder().build());

        // Act – feed the JSON via an InputStream to the method under test
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        ReadOptions options = new ReadOptionsBuilder().build(); // default options
        Employee result = JsonIo.toObjects(in, options, Employee.class);

        // Assert – the deserialized object must be equal to the original
        assertEquals("Deserialized object should match the original", original, result);
    }

    // Simple POJO used for the test
    public static class Employee {
        private int id;
        private String name;
        private List<String> skills;

        // Required no‑arg constructor for JsonIo deserialization
        public Employee() {}

        public Employee(int id, String name, List<String> skills) {
            this.id = id;
            this.name = name;
            this.skills = skills;
        }

        // Getters and setters (JsonIo uses them via reflection)
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public List<String> getSkills() { return skills; }
        public void setSkills(List<String> skills) { this.skills = skills; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            return id == that.id &&
                    Objects.equals(name, that.name) &&
                    Objects.equals(skills, that.skills);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, name, skills);
        }

        @Override
        public String toString() {
            return "Employee{id=" + id + ", name='" + name + "', skills=" + skills + '}';
        }
    }
}
