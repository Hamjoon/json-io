package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonIo_toJava_3_SBDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public String name;
        public int age;

        // Needed for JsonIo to instantiate via reflection
        public Person() {}
    }

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1) Default behaviour – return fully‑instantiated Java objects
        // -----------------------------------------------------------------
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // JsonIo.toJava returns a builder; we finish the conversion with asClass(...)
        Person person = JsonIo.toJava(json, null).asClass(Person.class);

        assertNotNull("Person object should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // -----------------------------------------------------------------
        // 2) Using ReadOptions to request JsonObjects (i.e. Map representation)
        // -----------------------------------------------------------------
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // The builder can still be used; we ask for a Map as the target type
        @SuppressWarnings("unchecked")
        Map<String, Object> map = JsonIo.toJava(json, mapOptions).asClass(Map.class);

        assertNotNull("Map representation should not be null", map);
        assertThat(map, hasKey("name"));
        assertThat(map, hasKey("age"));
        assertEquals("Alice", map.get("name"));
        // JSON numbers may be parsed as Integer, Long or Double depending on the library version
        assertThat(map.get("age"), anyOf(is(30), is(30L), is(30.0)));
    }
}
