package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBUTest {

    /** Simple POJO used for the test */
    public static class Employee {
        public String name;
        public int age;

        // Default constructor required for JsonIo deserialization
        public Employee() {}
    }

    @Test
    public void testToJava() throws Exception {
        // JSON representing an Employee instance
        String json = "{\"name\":\"John\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Perform the conversion using the default options
        Employee employee = (Employee) JsonIo.toJava(in);

        // Verify that the fields were populated correctly
        assertNotNull("Deserialized employee should not be null", employee);
        assertEquals("John", employee.name);
        assertEquals(30, employee.age);
    }
}
