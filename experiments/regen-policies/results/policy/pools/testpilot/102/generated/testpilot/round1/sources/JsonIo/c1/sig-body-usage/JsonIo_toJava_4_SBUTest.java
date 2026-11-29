package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBUTest {

    /** Simple POJO used for the test. */
    public static class Employee {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Employee() { }
    }

    @Test
    public void testToJava() throws Exception {
        // JSON representing an Employee instance
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes("UTF-8"));

        // Build default read options (no special features)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Deserialize the JSON from the InputStream
        Employee emp = JsonIo.toJava(in, options).asClass(Employee.class);

        // Verify that the fields were populated correctly
        assertNotNull("Deserialized employee should not be null", emp);
        assertEquals("Name should be deserialized correctly", "Alice", emp.name);
        assertEquals("Age should be deserialized correctly", 30, emp.age);
    }
}
