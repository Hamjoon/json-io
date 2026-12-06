package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.Assert.*;

public class JsonIo_toObjects_9_SDTest {

    /** Simple POJO used for JSON deserialization */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }
    }

    @Test
    public void testToObjects() throws Exception {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Convert the JSON string to an InputStream
        InputStream in = new ByteArrayInputStream(json.getBytes("UTF-8"));

        // Call the legacy toObjects method (ReadOptions = null uses defaults)
        Person result = JsonIo.toObjects(in, (ReadOptions) null, Person.class);

        // Verify that the deserialized object contains the expected data
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
