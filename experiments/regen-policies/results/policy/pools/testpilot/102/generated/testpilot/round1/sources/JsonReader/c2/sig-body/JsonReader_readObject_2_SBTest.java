package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_readObject_2_SBTest {

    // Simple POJO used for deserialization test
    public static class Person {
        public String name;          // public field for json-io to set
        public Person() {}          // no‑arg constructor required
    }

    @Test
    public void testReadObject() {
        // JSON representing a Person with name "Bob"
        String json = "{\"name\":\"Bob\"}";

        // JsonReader parses the JSON string
        JsonReader reader = new JsonReader(json);

        // Invoke the method under test: readObject(Type)
        Person result = reader.readObject(Person.class);

        // Verify that the returned object is correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Bob", result.name);
    }
}
