package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SDUTest {

    // Simple POJOs used for the test
    public static class Department {
        public String name;
        public Department(String name) { this.name = name; }
    }

    public static class Employee {
        public String name;
        public int age;
        public Department department;
        public Employee(String name, int age, Department department) {
            this.name = name;
            this.age = age;
            this.department = department;
        }
    }

    @Test
    public void testDeepCopy() {
        // Build original object graph
        Department dept = new Department("Engineering");
        Employee original = new Employee("Alice", 28, dept);

        // Perform deep copy using JsonIo (null options = defaults)
        Employee copy = JsonIo.deepCopy(original, null, null);

        // Verify that a new instance was created
        assertNotSame("Deep copy should produce a different Employee instance", original, copy);
        // Verify primitive and String fields are equal
        assertEquals("Name should be copied", original.name, copy.name);
        assertEquals("Age should be copied", original.age, copy.age);
        // Verify nested object is also deep‑copied (different instance but same data)
        assertNotSame("Department should be deep‑copied", original.department, copy.department);
        assertEquals("Department name should be copied", original.department.name, copy.department.name);

        // Mutate the copy and ensure original remains unchanged
        copy.name = "Bob";
        copy.age = 35;
        copy.department.name = "Research";

        assertEquals("Original name must stay unchanged", "Alice", original.name);
        assertEquals("Original age must stay unchanged", 28, original.age);
        assertEquals("Original department name must stay unchanged", "Engineering", original.department.name);
    }
}
