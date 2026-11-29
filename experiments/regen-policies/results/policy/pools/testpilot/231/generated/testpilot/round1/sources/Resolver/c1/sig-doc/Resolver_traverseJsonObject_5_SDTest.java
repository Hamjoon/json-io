package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SDTest {

    // Simple POJO used for the test
    public static class Person {
        public String name;
        public int age;
        public Address address;
    }

    // Nested POJO used for the test
    public static class Address {
        public String city;
        public int zip;
    }

    @Test
    public void testTraverseJsonObject() throws Exception {
        // JSON that includes type hints for both Person and Address
        String json = "{"
                + "\"@type\":\"com.cedarsoftware.io.Resolver_traverseJsonObject_5_SDTest$Person\","
                + "\"name\":\"Bob\","
                + "\"age\":25,"
                + "\"address\":{"
                + "   \"@type\":\"com.cedarsoftware.io.Resolver_traverseJsonObject_5_SDTest$Address\","
                + "   \"city\":\"NY\","
                + "   \"zip\":10001"
                + "}"
                + "}";

        // Parse the JSON into a JsonObject (actually a Map<String,Object>)
        JsonReader reader = new JsonReader();
        Object root = reader.read(json);
        assertTrue("Root object should be a Map", root instanceof Map);

        // Resolve the Map into a concrete Java object graph
        Resolver resolver = new Resolver();
        Object result = resolver.traverseJsonObject((Map<String, Object>) root);

        // Verify the top‑level object is a Person and its fields are populated
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // Verify the nested Address object is correctly created and populated
        assertNotNull("Address should not be null", person.address);
        assertEquals("NY", person.address.city);
        assertEquals(10001, person.address.zip);
    }
}
