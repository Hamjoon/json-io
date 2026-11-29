package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code JsonReader#readObject(Type)} method.
 */
public class JsonReader_readObject_2_SBTest {

    /** Simple POJO used for deserialization tests. */
    public static class Person {
        public String name;
        public int age;

        // Json-io requires a no‑arg constructor.
        public Person() {}
    }

    @Test
    public void testReadObject() {
        // --- 1. Successful deserialization into a concrete class -----------------
        String json = "{\"name\":\"Alice\",\"age\":30}";
        JsonReader reader = new JsonReader(new ReadOptions(json));
        Person person = reader.readObject(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Name should be deserialized correctly", "Alice", person.name);
        assertEquals("Age should be deserialized correctly", 30, person.age);

        // --- 2. Successful deserialization into a generic type (Map) ---------------
        // Need a fresh reader because the previous one has already consumed the input.
        JsonReader mapReader = new JsonReader(new ReadOptions(json));
        java.util.Map<String, Object> map = mapReader.readObject(java.util.Map.class);
        assertNotNull("Deserialized map should not be null", map);
        assertThat("Map should contain the expected name entry", map,
                Matchers.hasEntry("name", (Object) "Alice"));
        assertThat("Map should contain the expected age entry", map,
                Matchers.hasEntry("age", (Object) 30));
    }
}
