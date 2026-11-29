package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class JsonIo_toJava_4_SBDUTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // ----- Happy path: convert a valid JSON InputStream to a POJO -----
        String json = "{\"name\":\"Alice\",\"age\":25}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));

        // Using default options (null) – JsonIo should treat null as “use defaults”.
        Person result = JsonIo.toJava(in, null).asClass(Person.class);

        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(25, result.age);

        // ----- Error path: passing a null InputStream must throw IllegalArgumentException -----
        try {
            // Cast null to InputStream to disambiguate the overloaded toJava method
            JsonIo.toJava((InputStream) null, null);
            fail("Expected IllegalArgumentException when InputStream is null");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
