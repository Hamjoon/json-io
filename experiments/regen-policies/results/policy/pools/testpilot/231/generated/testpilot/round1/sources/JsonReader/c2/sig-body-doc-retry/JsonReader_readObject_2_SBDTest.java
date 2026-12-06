package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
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
        ReadOptions options = new ReadOptions().setReader(new StringReader(json));
        JsonReader reader = new JsonReader(options);

        Person person = reader.readObject(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("John", person.name);
        assertEquals(30, person.age);

        // ----- Test handling of explicit JSON null -----
        ReadOptions nullOptions = new ReadOptions().setReader(new StringReader("null"));
        JsonReader nullReader = new JsonReader(nullOptions);
        Object result = nullReader.readObject(Object.class);
        assertNull("Result should be null when JSON literal is null", result);
    }
}
