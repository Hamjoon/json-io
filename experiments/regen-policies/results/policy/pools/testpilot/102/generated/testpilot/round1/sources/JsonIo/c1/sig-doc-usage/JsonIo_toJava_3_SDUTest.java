package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

/**
 * Tests for {@link JsonIo#toJava(String, ReadOptions)}.
 */
public class JsonIo_toJava_3_SDUTest {

    /** Simple POJO used for JSON deserialization tests. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // --------------------------------------------------------------------
        // 1. Default behaviour – JSON string is converted directly to a POJO.
        // --------------------------------------------------------------------
        String json = "{\"name\":\"Alice\",\"age\":30}";
        Person person = JsonIo.toJava(json, null).asClass(Person.class);

        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Name should be deserialized correctly", "Alice", person.name);
        assertEquals("Age should be deserialized correctly", 30, person.age);

        // --------------------------------------------------------------------
        // 2. Using ReadOptions#returnAsJsonObjects – JSON is first parsed into a Map.
        // --------------------------------------------------------------------
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOptions).asClass(Map.class);

        assertNotNull("Map representation should not be null", map);
        assertThat("Map should contain the expected name entry",
                map, Matchers.hasEntry("name", "Alice"));
        assertThat("Map should contain the expected age entry",
                map, Matchers.hasEntry("age", 30));
    }
}
