package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createJavaFromJson_15_STest {

    // Simple POJO used for deserialization testing
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testCreateJavaFromJson() {
        // JSON that encodes a Person instance – note the fully‑qualified inner‑class name uses '$'
        String json = "{\"@type\":\"com.cedarsoftware.io.Resolver_createJavaFromJson_15_STest$Person\",\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON into the intermediate representation used by Json‑io
        JsonReader reader = new JsonReader();
        Object root = reader.read(json);

        // Resolve the intermediate representation into a concrete Java object
        Resolver resolver = new Resolver();
        Object result = resolver.createJavaFromJson(root);

        // Verify that the result is a Person with the expected field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name);
        assertEquals(30, p.age);
    }
}
