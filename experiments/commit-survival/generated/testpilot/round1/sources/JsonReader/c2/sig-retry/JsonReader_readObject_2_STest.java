package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_readObject_2_STest {

    // Simple POJO used for deserialization testing
    public static class Person {
        public String name;
        public int age;

        // Json-io requires a no‑arg constructor
        public Person() {}
    }

    @Test
    public void testReadObject() {
        // JSON that matches the Person structure
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // JsonReader provides a static method for deserialization
        Person result = JsonReader.readObject(json, Person.class);

        // Verify that the object was created correctly
        assertNotNull("Resulting object should not be null", result);
        assertEquals("Name should be deserialized correctly", "Alice", result.name);
        assertEquals("Age should be deserialized correctly", 30, result.age);
    }
}
