package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class Resolver_createJavaFromJson_15_STest {

    // Simple POJO used for deserialization testing
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testCreateJavaFromJson() throws Exception {
        // JSON that encodes a Person instance – note the fully‑qualified inner‑class name uses '$'
        String json = "{\"@type\":\"com.cedarsoftware.io.Resolver_createJavaFromJson_15_STest$Person\",\"name\":\"Alice\",\"age\":30}";

        // JsonReader now requires an InputStream and ReadOptions; it will also resolve the JSON
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)),
                new ReadOptions()
        );

        // Resolve the intermediate representation into a concrete Java object
        Object result = reader.read();

        // Verify that the result is a Person with the expected field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name);
        assertEquals(30, p.age);
    }
}
