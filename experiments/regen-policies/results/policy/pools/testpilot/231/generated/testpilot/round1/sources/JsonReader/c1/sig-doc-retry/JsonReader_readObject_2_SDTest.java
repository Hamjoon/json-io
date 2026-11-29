package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_readObject_2_SDTest {

    /**
     * Simple POJO used for deserialization.
     */
    public static class Person {
        // fields must be public (or have getters/setters) for json‑io default reflection handling
        public String name;
        public int age;

        // no‑arg constructor required by the library
        public Person() {
        }
    }

    @Test
    public void testReadObject() {
        // JSON that represents a Person instance
        String json = "{\"name\":\"Bob\",\"age\":30}";

        // JsonReader expects a java.io.Reader, not a raw String
        JsonReader reader = new JsonReader(new StringReader(json));

        // Use the Class object as the Type argument – Class implements java.lang.reflect.Type
        Type personType = Person.class;

        // Invoke the method under test
        Person result = reader.readObject(personType);

        // Verify that the object was correctly instantiated and populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Bob", result.name);
        assertEquals(30, result.age);
    }
}
