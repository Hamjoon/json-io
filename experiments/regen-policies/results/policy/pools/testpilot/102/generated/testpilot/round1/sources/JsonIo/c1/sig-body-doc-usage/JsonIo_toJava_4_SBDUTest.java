package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBDUTest {

    // Simple POJO used for the test
    public static class Employee {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Employee() {}
    }

    @Test
    public void testToJava() {
        // JSON representing an Employee instance
        String json = "{\"name\":\"John\",\"age\":30}";

        // Convert the JSON string to an InputStream
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use default read options (null would also work, but we explicitly build one)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Perform the conversion
        Employee employee = JsonIo.toJava(in, options).asClass(Employee.class);

        // Verify the result
        assertNotNull("Resulting Employee should not be null", employee);
        assertEquals("Name should be deserialized correctly", "John", employee.name);
        assertEquals("Age should be deserialized correctly", 30, employee.age);
    }
}
