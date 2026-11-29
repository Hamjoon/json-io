package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SBDUTest {

    // Simple POJO used for the deep‑copy test
    public static class Employee {
        private String name;
        private int id;
        private Department dept;
        private List<String> skills = new ArrayList<>();

        public Employee() {} // needed for JsonIo deserialization

        public Employee(String name, int id, Department dept) {
            this.name = name;
            this.id = id;
            this.dept = dept;
        }

        // getters / setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public Department getDept() { return dept; }
        public void setDept(Department dept) { this.dept = dept; }

        public List<String> getSkills() { return skills; }
        public void setSkills(List<String> skills) { this.skills = skills; }
    }

    public static class Department {
        private String name;

        public Department() {} // needed for JsonIo deserialization

        public Department(String name) {
            this.name = name;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
    }

    @Test
    public void testDeepCopy() {
        // Build original object graph
        Department dept = new Department("Engineering");
        Employee original = new Employee("Alice", 42, dept);
        original.getSkills().addAll(Arrays.asList("Java", "JSON"));

        // Perform deep copy with default (null) options
        Employee copy = (Employee) JsonIo.deepCopy(original, null, null);

        // Verify that the copy is not the same instance
        assertNotSame("Copy should be a different instance", original, copy);

        // Verify primitive and immutable fields are equal
        assertEquals("Name should be copied", original.getName(), copy.getName());
        assertEquals("Id should be copied", original.getId(), copy.getId());

        // Verify collection field is deep‑copied (different instance but same content)
        assertNotSame("Skills list should be a different instance", original.getSkills(), copy.getSkills());
        assertEquals("Skills content should be equal", original.getSkills(), copy.getSkills());

        // Verify nested object is deep‑copied
        assertNotSame("Department should be a different instance", original.getDept(), copy.getDept());
        assertEquals("Department name should be equal", original.getDept().getName(), copy.getDept().getName());

        // Mutate the copy and ensure original is unchanged
        copy.setName("Bob");
        copy.getDept().setName("Marketing");
        copy.getSkills().add("Testing");

        assertEquals("Original name must stay unchanged", "Alice", original.getName());
        assertEquals("Original department name must stay unchanged", "Engineering", original.getDept().getName());
        assertFalse("Original skills list must not contain new skill", original.getSkills().contains("Testing"));

        // Verify that deepCopy returns null when source is null
        assertNull("deepCopy(null,…) must return null", JsonIo.deepCopy(null, null, null));
    }
}
