package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class JsonIo_toJava_4_SBDTest {

    /** Simple POJO used for JSON deserialization in the test. */
    public static class Person {
        public String name;
        public int age;

        // JsonIo requires a no‑arg constructor.
        public Person() {
        }
    }

    @Test
    public void testToJava() throws Exception {
        // ----- Happy path: deserialize a valid JSON document -----
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Use default read options (null would also work – JsonIo substitutes defaults internally)
        ReadOptions options = new ReadOptions();

        Person person = JsonIo.toJava(in, options).asClass(Person.class);
        assertNotNull("Deserialized object should not be null", person);
        assertEquals("Name field should be deserialized correctly", "Alice", person.name);
        assertEquals("Age field should be deserialized correctly", 30, person.age);

        // ----- Error case: passing a null InputStream should throw IllegalArgumentException -----
        try {
            JsonIo.toJava(null, options);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
