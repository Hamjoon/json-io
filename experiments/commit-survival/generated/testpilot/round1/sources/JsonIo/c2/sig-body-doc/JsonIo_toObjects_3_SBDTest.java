package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonIo_toObjects_3_SBDTest {

    /** Simple POJO used for deserialization testing */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToObjects() {
        // JSON representing a Person instance
        String json = "{\"name\":\"Bob\",\"age\":42}";

        // 1️⃣  Deserialize to a concrete type (Person)
        Person person = JsonIo.toObjects(json, null, Person.class);
        assertNotNull("Deserialized Person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(42, person.age);

        // 2️⃣  Deserialize to a generic Map when the root type is Map.class
        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toObjects(json, null, Map.class);
        assertNotNull("Deserialized Map should not be null", map);
        assertThat(map, hasEntry("name", (Object) "Bob"));
        // JsonIo returns numbers as Integer (or Long) depending on the value; accept both
        assertTrue("Age entry should be a Number", map.get("age") instanceof Number);
        assertEquals(42, ((Number) map.get("age")).intValue());

        // 3️⃣  Verify that passing a null root type yields a Map as the best‑guess
        @SuppressWarnings("unchecked")
        Map<String, Object> guessed = JsonIo.toObjects(json, null, null);
        assertNotNull("Guessed result should not be null", guessed);
        assertThat(guessed, hasEntry("name", (Object) "Bob"));
        assertEquals(42, ((Number) guessed.get("age")).intValue());
    }
}
