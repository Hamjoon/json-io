package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testTraverseJsonObject() {
        // Build a JsonObject that represents a Person instance.
        JsonObject root = new JsonObject();
        // The key that json‑io uses to store the concrete class name.
        // In the current version of json‑io the constant is JsonReader.TYPE_NAME.
        root.put(JsonReader.TYPE_NAME, Person.class.getName());
        root.put("name", "Alice");
        root.put("age", 30);

        // Resolve the JsonObject into a real Java object.
        // Resolver is abstract; obtain an instance via the static factory method.
        Resolver resolver = Resolver.getResolver();
        Person result = resolver.<Person>traverseJsonObject(root);

        // Verify that the object was created and populated correctly.
        assertNotNull("Resolver should return a non‑null object", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
