package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SDUTest {

    /** Simple POJO used for the test */
    public static class Employee {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Employee() {
        }
    }

    @Test
    public void testToObjects() throws Exception {
        // JSON representing an Employee instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Create an InputStream from the JSON string
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Configure ReadOptions to close the stream after deserialization
        ReadOptions options = new ReadOptionsBuilder()
                .closeStream(true)   // ensure the stream is closed by JsonIo
                .build();

        // Deserialize
        Employee emp = JsonIo.toObjects(in, options, Employee.class);

        // Verify the result
        assertNotNull("Deserialized object should not be null", emp);
        assertEquals("Name should be deserialized correctly", "Alice", emp.name);
        assertEquals("Age should be deserialized correctly", 30, emp.age);

        // The stream should now be closed – attempting to read should throw an IOException
        try {
            in.read();
            fail("Stream should have been closed by JsonIo.toObjects");
        } catch (Exception ignored) {
            // Expected – stream is closed
        }
    }
}
