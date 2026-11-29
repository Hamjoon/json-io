package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBUTest {

    /** Simple POJO used for deep‑copy verification. */
    public static class Employee {
        public String name;
        public int id;
        public Employee manager;   // nested object to test deep copy of sub‑objects

        // No‑arg constructor required by JsonIo
        public Employee() {}

        public Employee(String name, int id, Employee manager) {
            this.name = name;
            this.id = id;
            this.manager = manager;
        }
    }

    @Test
    public void testDeepCopy() {
        // ----- arrange -------------------------------------------------------
        Employee manager = new Employee("Bob", 2, null);
        Employee original = new Employee("Alice", 1, manager);

        // ----- act -----------------------------------------------------------
        Employee copy = (Employee) JsonIo.deepCopy(original, null, null);
        Employee nullCopy = (Employee) JsonIo.deepCopy(null, null, null);

        // ----- assert --------------------------------------------------------
        // null handling
        assertNull("deepCopy(null) should return null", nullCopy);

        // copy is a different instance
        assertNotSame("deepCopy should return a new instance", original, copy);
        // primitive and String fields are equal
        assertEquals("Name should be copied", original.name, copy.name);
        assertEquals("Id should be copied", original.id, copy.id);

        // nested manager object is also deep‑copied
        assertNotNull("Manager should be copied", copy.manager);
        assertNotSame("Manager should be a new instance", original.manager, copy.manager);
        assertEquals("Manager name should be copied", original.manager.name, copy.manager.name);
        assertEquals("Manager id should be copied", original.manager.id, copy.manager.id);

        // modifications to the copy must not affect the original
        copy.name = "Changed";
        copy.manager.name = "Charlie";

        assertEquals("Original name must stay unchanged", "Alice", original.name);
        assertEquals("Original manager name must stay unchanged", "Bob", original.manager.name);
        assertEquals("Copy name should reflect change", "Changed", copy.name);
        assertEquals("Copy manager name should reflect change", "Charlie", copy.manager.name);
    }
}
