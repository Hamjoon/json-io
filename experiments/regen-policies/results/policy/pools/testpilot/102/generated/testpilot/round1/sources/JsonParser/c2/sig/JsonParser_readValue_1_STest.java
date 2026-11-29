package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonParser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringReader;
import java.lang.reflect.Type;

/**
 * Tests the {@link JsonParser#readValue(Type)} method.
 */
public class JsonParser_readValue_1_STest {

    /** Simple POJO used for deserialization. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonParser
        public Person() {}
    }

    @Test
    public void testReadValue() throws Exception {
        // JSON that matches the Person class
        String json = "{\"name\":\"Bob\",\"age\":30}";

        // JsonParser needs a Reader and a JsonReader instance
        JsonReader jsonReader = new JsonReader();               // default configuration
        JsonParser parser = new JsonParser(new StringReader(json), jsonReader);

        // Ask the parser to read a value of the suggested type Person.class
        Type suggestedType = Person.class;
        Object result = parser.readValue(suggestedType);

        // Verify that the result is a Person instance with the expected field values
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Bob", p.name);
        assertEquals(30, p.age);
    }
}
