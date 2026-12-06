package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.options.ReadOptionsBuilder;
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

        // Use default read options (no special features enabled)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Perform the conversion
        Employee employee = JsonIo.toJava(in, options).asClass(Employee.class);

        // Verify that the fields were populated correctly
        assertNotNull("Deserialized employee should not be null", employee);
        assertEquals("John", employee.name);
        assertEquals(30, employee.age);
    }
}
