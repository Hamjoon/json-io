package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toObjects_4_SDTest {

    /** Simple POJO used for deserialization verification. */
    public static class Person {
        public String name;
        public int age;

        // Json-io requires a no‑arg constructor
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // 1️⃣  Simple object deserialization with an explicit root type
        String jsonPerson = "{\"name\":\"Bob\",\"age\":42}";
        InputStream personStream = new ByteArrayInputStream(jsonPerson.getBytes(StandardCharsets.UTF_8));
        Person person = JsonIo.toObjects(personStream, null, Person.class);
        assertNotNull("Deserialized Person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(42, person.age);

        // 2️⃣  Deserialization without providing a root type – expect a JsonObject
        String jsonObject = "{\"city\":\"Paris\",\"population\":2148000}";
        InputStream objectStream = new ByteArrayInputStream(jsonObject.getBytes(StandardCharsets.UTF_8));
        JsonObject jsonObj = JsonIo.toObjects(objectStream, null, null);
        assertNotNull("JsonObject should not be null", jsonObj);
        // JsonObject implements Map, so we can verify it behaves like a map
        assertTrue("JsonObject should behave like a Map", jsonObj instanceof Map);
        assertEquals("Paris", jsonObj.get("city"));
        assertEquals(2148000L, jsonObj.get("population")); // numbers are deserialized as Long by default

        // 3️⃣  Deserialization of a JSON array into a List
        String jsonArray = "[\"red\",\"green\",\"blue\"]";
        InputStream arrayStream = new ByteArrayInputStream(jsonArray.getBytes(StandardCharsets.UTF_8));
        @SuppressWarnings("unchecked")
        List<String> colors = JsonIo.toObjects(arrayStream, null, List.class);
        assertNotNull("Deserialized List should not be null", colors);
        assertEquals(3, colors.size());
        assertEquals("red", colors.get(0));
        assertEquals("green", colors.get(1));
        assertEquals("blue", colors.get(2));
    }
}
