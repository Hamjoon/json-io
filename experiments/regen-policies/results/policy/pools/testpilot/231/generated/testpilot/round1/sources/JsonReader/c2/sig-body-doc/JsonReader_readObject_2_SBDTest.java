package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests for {@link JsonReader#readObject(java.lang.reflect.Type)}.
 */
public class JsonReader_readObject_2_SBDTest {

    /** Simple POJO used for deserialization. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonReader
        public Person() {}
    }

    @Test
    public void testReadObject() {
        // ----- Test normal POJO deserialization -----
        String json = "{\"name\":\"John\",\"age\":30}";
        JsonReader reader = new JsonReader(new StringReader(json));

        Person person = reader.readObject(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("John", person.name);
        assertEquals(30, person.age);

        // ----- Test handling of explicit JSON null -----
        JsonReader nullReader = new JsonReader(new StringReader("null"));
        Object result = nullReader.readObject(Object.class);
        assertNull("Result should be null when JSON literal is null", result);
    }
}
