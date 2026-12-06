package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SDUTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() { }

        // Convenience constructor for readability (not used by JsonIo)
        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJava() {
        // ----- Happy path: deserialize JSON from InputStream -----
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // JsonIo.toJava returns a builder; we finish the conversion with asClass(...)
        Person result = JsonIo.toJava(in, null).asClass(Person.class);

        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);

        // ----- Error path: passing a null InputStream should throw IllegalArgumentException -----
        try {
            // Cast null to InputStream to disambiguate the overloaded method call
            JsonIo.toJava((InputStream) null, null);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
