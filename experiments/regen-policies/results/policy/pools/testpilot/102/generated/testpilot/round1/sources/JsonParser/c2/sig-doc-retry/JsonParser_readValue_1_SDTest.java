package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.io.StringReader;

import static org.junit.Assert.*;

public class JsonParser_readValue_1_SDTest {

    // Simple POJO used for object deserialization test
    public static class Person {
        public String name;
        public int age;

        // json‑io uses reflection, so a no‑arg constructor is sufficient
        public Person() {}
    }

    @Test
    public void testReadValue() throws Exception {
        // ----- Test reading a JSON string value -----
        String jsonString = "\"hello world\"";
        JsonParser stringParser = new JsonParser(
                new FastReader(new StringReader(jsonString)),
                new JsonReaderResolver());
        Object stringResult = stringParser.readValue(String.class);
        assertTrue(stringResult instanceof String);
        assertEquals("hello world", stringResult);

        // ----- Test reading a JSON numeric value -----
        String jsonNumber = "12345";
        JsonParser numberParser = new JsonParser(
                new FastReader(new StringReader(jsonNumber)),
                new JsonReaderResolver());
        Object numberResult = numberParser.readValue(Integer.class);
        assertTrue(numberResult instanceof Integer);
        assertEquals(Integer.valueOf(12345), numberResult);

        // ----- Test reading a JSON object into a POJO -----
        String jsonObject = "{\"name\":\"Bob\",\"age\":30}";
        JsonParser objectParser = new JsonParser(
                new FastReader(new StringReader(jsonObject)),
                new JsonReaderResolver());
        Object pojoResult = objectParser.readValue(Person.class);
        assertTrue(pojoResult instanceof Person);
        Person person = (Person) pojoResult;
        assertEquals("Bob", person.name);
        assertEquals(30, person.age);
    }
}
