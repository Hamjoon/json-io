package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBDTest {

    // Simple POJO used for the conversion test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // 1️⃣ Parse a JSON string into a JsonObject (Map) using the "returnAsJsonObjects" option
        String json = "{\"name\":\"Alice\",\"age\":30}";
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // The first call returns a builder; we ask for a Map representation
        @SuppressWarnings("unchecked")
        Map<String, Object> jsonMap = JsonIo.toJava(json, mapOptions)
                .asClass(Map.class);

        // Verify that the map contains the expected entries
        assertEquals("Alice", jsonMap.get("name"));
        assertEquals(30, ((Number) jsonMap.get("age")).intValue());

        // 2️⃣ Convert the JsonObject (Map) to a concrete Java object
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        Person person = JsonIo.toJava(jsonMap, readOptions)
                .asClass(Person.class);

        // Verify that the resulting Person instance has the correct field values
        assertNotNull(person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
