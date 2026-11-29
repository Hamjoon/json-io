package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBUTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Department {
        public String name;

        public Department() {}                     // needed for deserialization
        public Department(String name) { this.name = name; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Department)) return false;
            Department that = (Department) o;
            return name != null ? name.equals(that.name) : that.name == null;
        }
    }

    public static class Employee {
        public String name;
        public Department dept;

        public Employee() {}                       // needed for deserialization
        public Employee(String name, Department dept) {
            this.name = name;
            this.dept = dept;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Employee)) return false;
            Employee that = (Employee) o;
            if (name != null ? !name.equals(that.name) : that.name != null) return false;
            return dept != null ? dept.equals(that.dept) : that.dept == null;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- 1. Normal object deep copy -----
        Department originalDept = new Department("Engineering");
        Employee originalEmp = new Employee("Alice", originalDept);

        // Perform deep copy with default (null) options
        Employee copyEmp = (Employee) JsonIo.deepCopy(originalEmp, null, null);

        // Verify that the copy is not the same instance
        assertNotSame("The copied Employee should be a different instance", originalEmp, copyEmp);
        // Verify that the nested Department is also a different instance
        assertNotSame("The nested Department should be a different instance", originalEmp.dept, copyEmp.dept);
        // Verify logical equality of the whole object graph
        assertEquals("The copied Employee should be equal in content", originalEmp, copyEmp);
        assertEquals("The nested Department should be equal in content", originalEmp.dept, copyEmp.dept);

        // Mutate the original and ensure the copy does NOT reflect the changes (deep copy semantics)
        originalEmp.name = "Bob";
        originalEmp.dept.name = "Marketing";

        assertEquals("Copy's name must remain unchanged after original mutation", "Alice", copyEmp.name);
        assertEquals("Copy's department name must remain unchanged after original mutation",
                "Engineering", copyEmp.dept.name);

        // ----- 2. Null source handling -----
        Object nullCopy = JsonIo.deepCopy(null, null, null);
        assertNull("deepCopy(null, ...) must return null", nullCopy);
    }
}
