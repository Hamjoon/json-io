package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayInputStream;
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

        // JsonReader now requires an InputStream and ReadOptions.
        // We use the default ReadOptions (empty constructor) for simplicity.
        ReadOptions options = new ReadOptions();
        JsonReader reader = new JsonReader(new ByteArrayInputStream(json.getBytes()), options);

        // Parse the JSON into a Java object graph (the library resolves @type automatically)
        Object result = reader.readObject();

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
