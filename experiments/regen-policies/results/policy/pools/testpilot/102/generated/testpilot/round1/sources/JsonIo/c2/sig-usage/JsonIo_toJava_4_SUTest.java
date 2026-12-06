package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SUTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required for JsonIo deserialization
        public Person() {}
    }

    @Test
    public void testToJava() throws Exception {
        // JSON representing a Person instance
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Create an InputStream from the JSON string
        try (InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8))) {
            // Build default read options (no special features enabled)
            ReadOptions readOptions = new ReadOptionsBuilder().build();

            // Perform the conversion
            Person result = JsonIo.toJava(in, readOptions).asClass(Person.class);

            // Verify the result
            assertNotNull("Resulting Person object should not be null", result);
            assertEquals("Name should be deserialized correctly", "Alice", result.name);
            assertEquals("Age should be deserialized correctly", 30, result.age);
        }
    }
}
