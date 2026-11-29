package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the Resolver#toJavaObjects(JsonObject, Type) method.
 */
public class Resolver_toJavaObjects_4_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testToJavaObjects() {
        // Build a JsonObject that represents a Person instance
        JsonObject json = new JsonObject();
        json.put("name", "Bob");
        json.put("age", 25);

        // Use a concrete Resolver implementation (JsonReader) to perform the conversion
        JsonReader resolver = new JsonReader("{}");   // JsonReader is a concrete subclass of Resolver
        Person result = resolver.toJavaObjects(json, Person.class);

        // Verify the conversion
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Bob", result.name);
        assertEquals(25, result.age);
    }
}
