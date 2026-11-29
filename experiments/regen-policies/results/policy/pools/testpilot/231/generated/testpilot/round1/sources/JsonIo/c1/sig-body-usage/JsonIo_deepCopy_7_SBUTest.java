package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBUTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Employee {
        public String name;
        public int age;
        public Employee manager;

        public Employee() { }

        public Employee(String name, int age, Employee manager) {
            this.name = name;
            this.age = age;
            this.manager = manager;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange -------------------------------------------------------
        Employee manager = new Employee("Alice", 45, null);
        Employee original = new Employee("Bob", 30, manager);

        // ----- act -----------------------------------------------------------
        // deepCopy with null ReadOptions / WriteOptions (the typical usage)
        Employee copy = (Employee) JsonIo.deepCopy(original, null, null);
        // also verify that a null source returns null
        Employee nullCopy = (Employee) JsonIo.deepCopy(null, null, null);

        // ----- assert ---------------------------------------------------------
        // The copy must be a different instance than the original
        assertNotSame("Copy should be a different object", original, copy);
        // The nested manager must also be a different instance
        assertNotSame("Nested manager should be a different object", original.manager, copy.manager);

        // All field values must be equal
        assertEquals("Name should be copied", original.name, copy.name);
        assertEquals("Age should be copied", original.age, copy.age);
        assertEquals("Manager name should be copied", original.manager.name, copy.manager.name);
        assertEquals("Manager age should be copied", original.manager.age, copy.manager.age);

        // Mutating the copy must not affect the original (prove deep copy)
        copy.name = "Robert";
        copy.manager.name = "Alicia";
        assertEquals("Original name must stay unchanged", "Bob", original.name);
        assertEquals("Original manager name must stay unchanged", "Alice", original.manager.name);

        // Null source should yield null result
        assertNull("deepCopy(null, …) must return null", nullCopy);
    }
}
