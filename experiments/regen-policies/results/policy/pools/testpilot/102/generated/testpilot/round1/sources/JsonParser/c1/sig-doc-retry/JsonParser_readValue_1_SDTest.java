package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.FastReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SDTest {

    /** Simple POJO used for object deserialization test */
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testReadValue() throws Exception {
        // ----- Test reading a JSON string -----
        String jsonString = "\"hello world\"";
        JsonParser stringParser = new JsonParser(new FastReader(new StringReader(jsonString)), (Resolver) null);
        Object stringResult = stringParser.readValue(String.class);
        assertTrue(stringResult instanceof String);
        assertEquals("hello world", stringResult);

        // ----- Test reading a JSON number as Integer -----
        String jsonNumber = "42";
        JsonParser intParser = new JsonParser(new FastReader(new StringReader(jsonNumber)), (Resolver) null);
        Object intResult = intParser.readValue(Integer.class);
        assertTrue(intResult instanceof Integer);
        assertEquals(42, intResult);

        // ----- Test reading a JSON object into a custom POJO -----
        String jsonObject = "{\"name\":\"Alice\",\"age\":30}";
        JsonParser objParser = new JsonParser(new FastReader(new StringReader(jsonObject)), (Resolver) null);
        Type personType = Person.class;
        Object personResult = objParser.readValue(personType);
        assertTrue(personResult instanceof Person);
        Person person = (Person) personResult;
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
