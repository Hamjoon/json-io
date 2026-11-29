package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SDTest {

    /**
     * Simple POJO used for the test.
     */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by json‑io
        public Person() {}
    }

    @Test
    public void testTraverseJsonObject() {
        // Build the JsonObject representation that json‑io would have produced
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("class", Person.class.getName()); // type hint
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);

        // JsonReader supplies the required configuration for Resolver.
        // Use the constructor that accepts ReadOptions (default options are fine).
        JsonReader reader = new JsonReader(new ReadOptions());

        // JsonReader is a concrete subclass of Resolver, so we can treat it as a Resolver.
        Resolver resolver = reader;

        // Invoke the method under test
        Object result = resolver.traverseJsonObject(jsonObject);

        // Verify that the result is a Person with the expected field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name);
        assertEquals(30, p.age);
    }
}
