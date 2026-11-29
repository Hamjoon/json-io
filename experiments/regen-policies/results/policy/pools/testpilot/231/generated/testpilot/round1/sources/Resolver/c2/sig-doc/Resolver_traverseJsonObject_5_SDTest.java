package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SDTest {

    /**
     * Simple POJO used for the test.  It must be public and have a no‑arg constructor
     * so that Resolver can instantiate it via reflection.
     */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by the resolver
        public Person() { }
    }

    @Test
    public void testTraverseJsonObject() {
        // JSON that includes the $type information so Resolver knows which class to create.
        String json = "{"
                + "\"$type\":\"com.cedarsoftware.io.Resolver_traverseJsonObject_5_SDTest$Person\","
                + "\"name\":\"Alice\","
                + "\"age\":25"
                + "}";

        // JsonReader parses the JSON into a JsonObject (which is just a Map<String,Object>).
        Object parsed = JsonReader.jsonReader().read(json);
        @SuppressWarnings("unchecked")
        JsonObject root = (JsonObject) parsed;   // JsonObject is an alias for Map<String,Object>

        // Resolve the JsonObject into a concrete Java object.
        Resolver resolver = new Resolver();
        Object result = resolver.traverseJsonObject(root);

        // Verify that the result is a Person instance with the expected field values.
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.name);
        assertEquals(25, person.age);
    }
}
