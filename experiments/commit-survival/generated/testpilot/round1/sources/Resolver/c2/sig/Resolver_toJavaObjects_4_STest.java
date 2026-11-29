package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by Resolver
        public Person() {}
    }

    @Test
    public void testToJavaObjects() {
        // Build a JsonObject that mimics the JSON: {"name":"Alice","age":30,"extra":"ignored"}
        JsonObject root = new JsonObject();
        root.put("name", "Alice");
        root.put("age", 30);
        root.put("extra", "ignored"); // field not present in Person – should be ignored

        // Convert the JsonObject to a Person instance
        Resolver resolver = new Resolver();
        Person result = resolver.toJavaObjects(root, Person.class);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
        // The extra field must not affect the conversion; there is no way to check it directly,
        // but the absence of an exception and correct values prove it was ignored.
    }
}
