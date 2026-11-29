package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonParser;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.StringReader;

/**
 * Tests for {@link JsonParser#readValue(java.lang.reflect.Type)}.
 */
public class JsonParser_readValue_1_SDTest {

    /** Simple POJO used for deserialization testing. */
    public static class Person {
        public String name;
        public int age;
    }

    @Test
    public void testReadValue() throws Exception {
        // JSON representing a simple object
        String json = "{\"name\":\"Alice\",\"age\":25}";

        // 1. Deserialize into a concrete POJO (Person)
        JsonParser pojoParser = new JsonParser(new StringReader(json));
        Object pojoResult = pojoParser.readValue(Person.class);
        assertTrue("Result should be a Person instance", pojoResult instanceof Person);
        Person person = (Person) pojoResult;
        assertEquals("Alice", person.name);
        assertEquals(25, person.age);

        // 2. Deserialize into a JsonObject (generic representation)
        JsonParser jsonObjParser = new JsonParser(new StringReader(json));
        Object jsonObjResult = jsonObjParser.readValue(JsonObject.class);
        assertTrue("Result should be a JsonObject instance", jsonObjResult instanceof JsonObject);
        JsonObject jsonObject = (JsonObject) jsonObjResult;
        assertEquals("Alice", jsonObject.get("name"));
        assertEquals(25L, jsonObject.get("age")); // JsonObject stores numbers as Long by default
    }
}
