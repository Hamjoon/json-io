package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.FastStringReader;
import org.junit.Test;
import static org.junit.Assert.*;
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

        // JsonReader needs a ReadOptions instance (no‑arg constructor works)
        ReadOptions options = new ReadOptions();
        JsonReader jsonReader = new JsonReader(options);

        // JsonParser expects a FastReader; FastStringReader wraps a String as a FastReader
        JsonParser parser = new JsonParser(new FastStringReader(json), jsonReader);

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
