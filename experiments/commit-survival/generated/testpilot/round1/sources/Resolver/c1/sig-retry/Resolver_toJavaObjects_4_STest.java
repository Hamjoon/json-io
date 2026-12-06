package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_STest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by the resolver
        public Person() { }
    }

    @Test
    public void testToJavaObjects() {
        // JSON that includes the @type hint so the resolver knows which class to instantiate
        String json = "{\"@type\":\"com.cedarsoftware.io.Resolver_toJavaObjects_4_STest$Person\",\"name\":\"Alice\",\"age\":30}";

        // Parse the JSON into the internal JsonObject representation
        JsonObject jsonObj = (JsonObject) JsonReader.jsonToJava(json);

        // Convert the JsonObject back into a concrete Java object using a concrete Resolver implementation
        JsonReader resolver = new JsonReader();
        Person result = resolver.toJavaObjects(jsonObj, Person.class);

        // Verify that the conversion succeeded and the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
