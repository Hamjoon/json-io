package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_SUTest {

    // Simple POJO used for deserialization
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // JSON that includes the @type metadata so JsonIo knows which class to instantiate
        String json = "{\"@type\":\"com.cedarsoftware.io.JsonIo_toJava_3_SUTest$Person\",\"name\":\"Alice\",\"age\":30}";

        // 1️⃣ Default deserialization to a concrete Java object
        ReadOptions defaultOpts = new ReadOptionsBuilder().build();
        Person person = JsonIo.toJava(json, defaultOpts).asClass(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // 2️⃣ Deserialization as generic JSON objects (Map) using the returnAsJsonObjects feature
        ReadOptions mapOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()   // ask JsonIo to give us a Map instead of a typed object
                .build();
        Map<String, Object> map = JsonIo.toJava(json, mapOpts).asClass(Map.class);
        assertNotNull("Resulting map should not be null", map);
        assertEquals("Alice", map.get("name"));
        // JsonIo stores numbers as Integer/Long/Double depending on the value; we normalise via Number
        assertTrue("Age should be a Number", map.get("age") instanceof Number);
        assertEquals(30, ((Number) map.get("age")).intValue());
    }
}
