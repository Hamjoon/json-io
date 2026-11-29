package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJava_3_SDUTest {

    /** Simple POJO used for JSON deserialization tests. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1. Normal deserialization to a concrete class using default options
        // -----------------------------------------------------------------
        String json = "{\"name\":\"Alice\",\"age\":30}";
        ReadOptions defaultOpts = new ReadOptionsBuilder().build();

        Person person = JsonIo.toJava(json, defaultOpts).asClass(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // -----------------------------------------------------------------
        // 2. Deserialization to an intermediate Map when returnAsJsonObjects() is set
        // -----------------------------------------------------------------
        ReadOptions mapOpts = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOpts).asClass(Map.class);
        assertNotNull("Resulting map should not be null", map);
        assertThat(map, allOf(
                hasEntry("name", (Object) "Alice"),
                hasEntry("age", (Object) 30)
        ));

        // -----------------------------------------------------------------
        // 3. Verify that a null JSON string is handled gracefully (treated as empty)
        // -----------------------------------------------------------------
        // Cast null to String to avoid ambiguous overload resolution
        Person emptyPerson = JsonIo.toJava((String) null, defaultOpts).asClass(Person.class);
        // With an empty JSON string, fields remain at default values (null / 0)
        assertNotNull(emptyPerson);
        assertNull(emptyPerson.name);
        assertEquals(0, emptyPerson.age);
    }
}
