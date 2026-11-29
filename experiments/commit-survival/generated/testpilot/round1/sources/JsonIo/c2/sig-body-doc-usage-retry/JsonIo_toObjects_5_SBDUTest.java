package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toObjects_5_SBDUTest {

    /** Simple POJO used for the test */
    public static class Employee {
        public String name;
        public int age;

        // default constructor required by Json-io
        public Employee() { }
    }

    @Test
    public void testToObjects() {
        // Build a JsonObject that mimics the structure produced by JsonIo when
        // the "returnAsJsonObjects()" option is used.
        JsonObject json = new JsonObject();
        json.put("@type", Employee.class.getName()); // type metadata
        json.put("name", "Alice");
        json.put("age", 25);

        // 1️⃣ Call with a null ReadOptions – JsonIo should substitute the default
        //    options (which return Java objects) and correctly materialise the POJO.
        Employee emp = JsonIo.toObjects(json, null, Employee.class);
        assertNotNull("Employee instance should not be null", emp);
        assertEquals("Alice", emp.name);
        assertEquals(25, emp.age);

        // 2️⃣ Call with a ReadOptions that explicitly requests JSON objects.
        //    JsonIo is required to override this and still return Java objects.
        ReadOptions readOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects(true)   // forces isReturningJavaObjects() == false
                .build();

        Employee empFromJsonOpts = JsonIo.toObjects(json, readOpts, Employee.class);
        assertNotNull("Employee instance should not be null when read options request JSON objects", empFromJsonOpts);
        assertEquals("Alice", empFromJsonOpts.name);
        assertEquals(25, empFromJsonOpts.age);
    }
}
