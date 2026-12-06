package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import com.cedarsoftware.io.resolver.Resolver;

/**
 * Tests the {@link JsonParser#readValue(Class)} method.
 */
public class JsonParser_readValue_1_STest {

    /** Simple POJO used for deserialization. */
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testReadValue() throws Exception {
        // JSON that represents a Person instance.
        String json = "{\"name\":\"Alice\",\"age\":25}";

        // JsonParser now expects a FastReader and a Resolver.
        FastStringReader fastReader = new FastStringReader(json);
        Resolver resolver = null; // default resolver is fine for this test

        JsonParser parser = new JsonParser(fastReader, resolver);

        // readValue returns Object, so we need to cast.
        Person result = (Person) parser.readValue(Person.class);

        // Verify that the deserialized object matches the JSON content.
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(25, result.age);
    }
}
