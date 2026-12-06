package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SUTest {

    /** Simple POJO used for the test */
    public static class Employee {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Employee() { }

        public Employee(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToObjects() {
        // ------------------------------------------------------------
        // 1️⃣  Build a JsonObject that represents an Employee instance
        // ------------------------------------------------------------
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 42);

        // ------------------------------------------------------------
        // 2️⃣  Create default read options (no special features)
        // ------------------------------------------------------------
        ReadOptions readOptions = new ReadOptionsBuilder().build();

        // ------------------------------------------------------------
        // 3️⃣  Invoke the SUT: JsonIo.toObjects(JsonObject,…)
        // ------------------------------------------------------------
        Employee result = JsonIo.toObjects(jsonObject, readOptions, Employee.class);

        // ------------------------------------------------------------
        // 4️⃣  Verify that the deserialized object matches the source data
        // ------------------------------------------------------------
        assertNotNull("Resulting Employee should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(42, result.age);
    }
}
