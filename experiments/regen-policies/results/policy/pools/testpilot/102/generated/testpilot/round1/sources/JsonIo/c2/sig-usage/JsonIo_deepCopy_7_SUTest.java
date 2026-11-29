package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SUTest {

    // Simple POJOs used for the deep‑copy test
    public static class Department {
        public String name;

        public Department() { }

        public Department(String name) {
            this.name = name;
        }
    }

    public static class Employee {
        public String name;
        public int id;
        public Department department;

        public Employee() { }

        public Employee(String name, int id, Department department) {
            this.name = name;
            this.id = id;
            this.department = department;
        }
    }

    @Test
    public void testDeepCopy() {
        // Arrange – create a source object with nested state
        Department dept = new Department("Engineering");
        Employee original = new Employee("Alice", 42, dept);

        // Act – perform a deep copy using JsonIo (null options are allowed)
        Employee copy = (Employee) JsonIo.deepCopy(original, (ReadOptions) null, (WriteOptions) null);

        // Assert – the copy is a different instance but has equal data
        assertNotNull("Copy should not be null", copy);
        assertNotSame("Copy should be a different object reference", original, copy);
        assertEquals("Name should be copied", original.name, copy.name);
        assertEquals("Id should be copied", original.id, copy.id);

        // Nested object must also be a different instance with equal content
        assertNotNull("Nested department should not be null", copy.department);
        assertNotSame("Nested department should be a different object reference",
                original.department, copy.department);
        assertEquals("Department name should be copied",
                original.department.name, copy.department.name);

        // Mutating the copy must not affect the original (proves deep copy)
        copy.name = "Bob";
        copy.department.name = "Marketing";

        assertEquals("Original name must remain unchanged", "Alice", original.name);
        assertEquals("Original department name must remain unchanged", "Engineering", original.department.name);
    }
}
