package com.cedarsoftware.io;

import org.junit.Test;

import static org.junit.Assert.*;

public class JsonReader_readObject_2_SBDTest {

    // Simple POJO used for deserialization testing
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testReadObject() {
        // ----- Test normal object deserialization -----
        String json = "{\"name\":\"Bob\",\"age\":25}";
        Person person = JsonReader.readObject(json, Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // ----- Test handling of JSON literal null -----
        Object result = JsonReader.readObject("null", Object.class);
        assertNull("Result should be null when JSON literal is null", result);
    }
}
