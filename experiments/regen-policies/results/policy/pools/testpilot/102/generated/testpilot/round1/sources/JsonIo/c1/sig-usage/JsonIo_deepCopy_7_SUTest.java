package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class JsonIo_deepCopy_7_SUTest {

    // Simple POJO used for the deep‑copy test
    public static class Employee {
        public String name;
        public int age;
        public List<String> skills;

        public Employee() { }

        public Employee(String name, int age, List<String> skills) {
            this.name = name;
            this.age = age;
            this.skills = skills;
        }
    }

    @Test
    public void testDeepCopy() {
        // Arrange – create an Employee with mutable state
        List<String> originalSkills = new ArrayList<>(Arrays.asList("Java", "SQL"));
        Employee original = new Employee("Alice", 30, originalSkills);

        // Act – deep copy using JsonIo (null options are allowed)
        Employee copy = (Employee) JsonIo.deepCopy(original, null, null);

        // Assert – the copy is a different instance
        assertNotSame("Copy should be a different object", original, copy);
        // Primitive and immutable fields should be equal
        assertEquals("Name should be equal", original.name, copy.name);
        assertEquals("Age should be equal", original.age, copy.age);
        // The mutable list should be equal in content but not the same reference
        assertNotSame("Skills list should be a different instance", original.skills, copy.skills);
        assertEquals("Skills content should be equal", original.skills, copy.skills);

        // Mutate the original list and verify the copy is unaffected
        original.skills.add("Python");
        assertEquals("Original list should now have 3 elements", 3, original.skills.size());
        assertEquals("Copy list should remain unchanged with 2 elements", 2, copy.skills.size());
        assertFalse("Copy list should not contain the newly added skill",
                copy.skills.contains("Python"));
    }
}
