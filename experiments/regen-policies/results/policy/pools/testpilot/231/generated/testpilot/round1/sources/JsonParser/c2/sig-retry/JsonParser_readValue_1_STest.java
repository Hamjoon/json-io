package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.util.FastStringReader;
import com.cedarsoftware.util.Resolver;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_STest {

    /** Simple POJO used for deserialization */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonParser
        public Person() { }
    }

    @Test
    public void testReadValue() throws IOException {
        // JSON that matches the Person POJO
        String json = "{\"name\":\"Bob\",\"age\":25}";

        // JsonParser expects a FastReader and a Resolver.
        // FastStringReader is a concrete FastReader that reads from a String.
        FastStringReader reader = new FastStringReader(json);
        Resolver resolver = new Resolver();

        JsonParser parser = new JsonParser(reader, resolver);

        // Ask the parser to read the value as a Person instance
        Type suggestedType = Person.class;
        @SuppressWarnings("unchecked")
        Person result = (Person) parser.readValue(suggestedType);

        // Verify that the fields were populated correctly
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Bob", result.name);
        assertEquals(25, result.age);
    }
}
