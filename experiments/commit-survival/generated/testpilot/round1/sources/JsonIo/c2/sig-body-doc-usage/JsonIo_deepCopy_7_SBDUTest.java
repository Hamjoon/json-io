package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBDUTest {

    /** Simple POJO used for deep‑copy verification. */
    static class Employee {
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
        // Build an object graph
        Employee mgr = new Employee("Alice", 45, null);
        Employee emp = new Employee("Bob", 30, mgr);

        // Deep‑copy using the default (null) ReadOptions / WriteOptions
        Employee copy = JsonIo.deepCopy(emp, null, null);

        // Verify the copy is a new instance with identical data
        assertNotNull(copy);
        assertNotSame(emp, copy);
        assertEquals(emp.name, copy.name);
        assertEquals(emp.age, copy.age);

        // Verify nested objects are also copied, not shared
        assertNotNull(copy.manager);
        assertNotSame(emp.manager, copy.manager);
        assertEquals(emp.manager.name, copy.manager.name);
        assertEquals(emp.manager.age, copy.manager.age);

        // Mutate the copy and ensure the original remains unchanged
        copy.name = "Robert";
        copy.manager.name = "Alicia";
        assertEquals("Bob", emp.name);
        assertEquals("Alice", emp.manager.name);

        // Null source should result in null output
        assertNull(JsonIo.deepCopy(null, null, null));
    }
}
