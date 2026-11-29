package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.FastStringReader;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // default constructor required by JsonParser
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testReadValue() throws Exception {
        // JSON that represents a Person instance
        String json = "{\"name\":\"Alice\",\"age\":25}";

        // JsonParser now expects a FastStringReader and a Resolver
        FastStringReader fastReader = new FastStringReader(json);
        Resolver resolver = new Resolver();               // default resolver
        JsonParser parser = new JsonParser(fastReader, resolver);

        // Ask the parser to read the value as a Person (the suggested type)
        Type suggestedType = Person.class;
        Object obj = parser.readValue(suggestedType);

        // Verify that the returned object is a Person and its fields are populated correctly
        assertTrue("Result should be an instance of Person", obj instanceof Person);
        Person p = (Person) obj;
        assertEquals("Alice", p.name);
        assertEquals(25, p.age);
    }
}
