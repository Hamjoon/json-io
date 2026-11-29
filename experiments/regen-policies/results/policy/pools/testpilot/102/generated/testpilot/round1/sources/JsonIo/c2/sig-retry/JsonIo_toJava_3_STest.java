package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_STest {

    /** Simple POJO used for the round‑trip test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required for JsonIo deserialization
        public Person() { }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    @Test
    public void testToJava() {
        // ------------------------------------------------------------
        // 1. Serialize a POJO to JSON
        // ------------------------------------------------------------
        Person original = new Person("Alice", 25);
        // JsonIo requires a WriteOptions instance; use the default builder.
        WriteOptions writeOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(original, writeOptions);

        // ------------------------------------------------------------
        // 2. Default deserialization (no ReadOptions) → should give Person
        // ------------------------------------------------------------
        Object defaultResult = JsonIo.toJava(json, null);
        assertTrue("Default deserialization should produce a Person instance", defaultResult instanceof Person);
        Person roundTrip = (Person) defaultResult;
        assertEquals("Alice", roundTrip.name);
        assertEquals(25, roundTrip.age);

        // ------------------------------------------------------------
        // 3. Deserialization with the 'useMaps' option → should give a Map
        // ------------------------------------------------------------
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .useMaps(true)
                .build();

        Object mapResult = JsonIo.toJava(json, mapOptions);
        assertTrue("When useMaps=true, result should be a Map", mapResult instanceof Map);

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) mapResult;
        assertEquals("Alice", map.get("name"));
        // age is deserialized as a Number (Integer)
        assertEquals(25, ((Number) map.get("age")).intValue());
    }
}
