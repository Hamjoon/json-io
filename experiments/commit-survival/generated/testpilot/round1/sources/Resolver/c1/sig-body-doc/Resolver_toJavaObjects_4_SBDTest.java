package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SBDTest {

    // Simple POJO used for the test – public fields are sufficient for json‑io to set values.
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToJavaObjects() {
        // Build a JsonObject that mimics the structure produced by JsonReader.
        JsonObject root = new JsonObject();
        root.put("name", "Bob");
        root.put("age", 25);

        // Resolve the JsonObject into a concrete Person instance.
        Resolver resolver = new Resolver();
        Person result = resolver.toJavaObjects(root, Person.class);

        // Verify that the resolver created the object and populated the fields correctly.
        assertNotNull("Resolver should return a non‑null Person instance", result);
        assertEquals("Name field should be populated from JsonObject", "Bob", result.name);
        assertEquals("Age field should be populated from JsonObject", 25, result.age);
    }
}
