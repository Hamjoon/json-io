package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_3_SDTest {

    /** Simple POJO used for deserialization verification. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // -----------------------------------------------------------------
        // 1) Default behaviour – return fully‑instantiated Java objects.
        // -----------------------------------------------------------------
        String json = "{\"name\":\"Bob\",\"age\":25}";
        Person person = JsonIo.toJava(json, null).asClass(Person.class);
        assertNotNull("Deserialized person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(25, person.age);

        // -----------------------------------------------------------------
        // 2) Using ReadOptions to request JsonObjects (i.e. Map representation).
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .returnAsJsonObjects();               // ask for Map view
        Map<?, ?> map = JsonIo.toJava(json, builder.build()).asClass(Map.class);
        assertNotNull("Map representation should not be null", map);
        assertEquals("Bob", map.get("name"));
        // JsonIo stores numbers as Number (Long/Integer/Double) – accept any Number with value 25
        Object ageObj = map.get("age");
        assertTrue("Age should be a Number", ageObj instanceof Number);
        assertEquals(25, ((Number) ageObj).intValue());
    }
}
