package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toObjects_3_SDTest {

    /** Simple POJO used for deserialization testing */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }
    }

    @Test
    public void testToObjects() {
        // -----------------------------------------------------------------
        // 1) Deserialize JSON into a concrete type (Person) and verify fields
        // -----------------------------------------------------------------
        String personJson = "{\"name\":\"Alice\",\"age\":30}";
        Person person = JsonIo.toObjects(personJson, null, Person.class);
        assertNotNull("Deserialized Person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // -----------------------------------------------------------------
        // 2) Deserialize the same JSON without specifying a root type.
        //    JsonIo should fall back to a Map representation.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toObjects(personJson, null, null);
        assertNotNull("Deserialized Map should not be null", map);
        assertEquals("Alice", map.get("name"));
        // JsonIo returns numbers as Long by default for integral values
        assertTrue("Age should be a Number", map.get("age") instanceof Number);
        assertEquals(30L, ((Number) map.get("age")).longValue());
    }
}
