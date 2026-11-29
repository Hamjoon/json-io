package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SDUTest {

    /** Simple POJO used for the test. */
    public static class Person {
        // JsonIo works with public fields (or getters/setters). Keeping it simple.
        public String name;
        public int age;
    }

    @Test
    public void testToJava() throws Exception {
        // JSON that matches the Person POJO
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Feed the JSON via an InputStream
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use default read options (no special features)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Parse the JSON – the builder returned by toJava is completed with asClass(...)
        Person person = JsonIo.toJava(in, options).asClass(Person.class);

        // Verify the object was populated correctly
        assertNotNull("Resulting Person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // By default the stream should be closed after parsing.
        // Attempting to read from it should throw an IOException.
        try {
            in.read();
            fail("Expected IOException because the InputStream should be closed after toJava()");
        } catch (IOException expected) {
            // Expected path – stream is closed.
        }
    }
}
