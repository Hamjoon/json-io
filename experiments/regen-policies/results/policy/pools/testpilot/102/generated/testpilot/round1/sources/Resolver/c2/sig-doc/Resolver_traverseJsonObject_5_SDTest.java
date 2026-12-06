package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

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
        Map<String, Object> jsonObject = new HashMap<>();
        jsonObject.put("class", Person.class.getName()); // type hint
        jsonObject.put("name", "Alice");
        jsonObject.put("age", 30);

        // Resolver needs a JsonReader instance (the reader supplies configuration,
        // missing‑field handling, etc.).  Using the default constructor is sufficient.
        JsonReader reader = new JsonReader();
        Resolver resolver = new Resolver(reader);

        // Invoke the method under test
        Object result = resolver.traverseJsonObject(jsonObject);

        // Verify that the result is a Person with the expected field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name);
        assertEquals(30, p.age);
    }
}
