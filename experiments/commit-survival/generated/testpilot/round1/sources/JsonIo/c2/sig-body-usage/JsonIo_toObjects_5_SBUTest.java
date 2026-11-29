package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SBUTest {

    // Simple POJO used for the test
    public static class Employee {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Employee() {}
    }

    @Test
    public void testToObjects() {
        // Build a JsonObject that represents an Employee instance
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);

        // Call the method under test with a null ReadOptions (default handling)
        Employee result = JsonIo.toObjects(json, null, Employee.class);

        // Verify that the returned object is correctly populated
        assertNotNull("Resulting Employee should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
