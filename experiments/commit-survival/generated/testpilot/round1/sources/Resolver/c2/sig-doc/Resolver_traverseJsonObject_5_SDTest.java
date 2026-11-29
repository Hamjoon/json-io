package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SDTest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by json‑io
        public Person() {}
    }

    @Test
    public void testTraverseJsonObject() {
        // Build the JsonObject that represents a Person instance.
        JsonObject json = new JsonObject();
        json.put("$type", Person.class.getName()); // type hint for json‑io
        json.put("name", "Alice");
        json.put("age", 30);

        // Resolve the JsonObject into a concrete Java object.
        Resolver resolver = new Resolver();
        Object result = resolver.traverseJsonObject(json);

        // Verify the result is a Person with the expected field values.
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name);
        assertEquals(30, p.age);
    }
}
