package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link JsonIo#toJava(String, ReadOptions)}.
 */
public class JsonIo_toJava_3_SBDTest {

    /** Simple POJO used for JSON → Java conversion. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1. Default behaviour – return fully‑instantiated Java objects.
        // -----------------------------------------------------------------
        String json = "{\"name\":\"Bob\",\"age\":25}";
        Person person = JsonIo.toJava(json, null).asClass(Person.class);
        assertNotNull("Person instance should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // -----------------------------------------------------------------
        // 2. Using ReadOptions to request a JsonObject (Map) representation.
        // -----------------------------------------------------------------
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOptions).asClass(Map.class);
        assertNotNull("Map representation should not be null", map);
        assertEquals("Bob", map.get("name"));
        // JsonIo may return numbers as Integer, Long, Double, etc.
        assertEquals(25, ((Number) map.get("age")).intValue());
    }
}
