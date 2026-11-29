package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code JsonIo.toJava(InputStream, ReadOptions)} overload.
 */
public class JsonIo_toJava_4_SBUTest {

    /** Simple POJO used for deserialization verification. */
    public static class Employee {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Employee() {}
    }

    @Test
    public void testToJava() throws Exception {
        // JSON payload that includes the @type hint so JsonIo knows which class to instantiate.
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toJava_4_SBUTest$Employee\",\"name\":\"John\",\"age\":30}";

        // Convert the JSON string to an InputStream as required by the API.
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Build default read options (no special features enabled).
        ReadOptions options = new ReadOptionsBuilder().build();

        // Perform the deserialization.
        Employee result = JsonIo.toJava(in, options).asClass(Employee.class);

        // Verify that the object was correctly reconstructed.
        assertNotNull("Deserialized employee should not be null", result);
        assertEquals("John", result.name);
        assertEquals(30, result.age);
    }
}
