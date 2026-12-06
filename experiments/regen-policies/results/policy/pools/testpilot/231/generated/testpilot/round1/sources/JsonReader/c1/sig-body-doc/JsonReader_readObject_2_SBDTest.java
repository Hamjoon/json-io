package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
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
        JsonReader reader = new JsonReader(json);
        Person person = reader.readObject(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // ----- Test handling of JSON literal null -----
        JsonReader nullReader = new JsonReader("null");
        Object result = nullReader.readObject(Object.class);
        assertNull("Result should be null when JSON literal is null", result);
    }
}
