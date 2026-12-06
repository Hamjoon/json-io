package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SDTest {

    /** Simple DTO used for the test */
    public static class Person {
        public String name;
        public int age;

        // for easier debugging
        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // JSON that includes a type hint so Json-io knows which class to instantiate.
        String json = "{"
                + "\"@type\":\"com.cedarsoftware.io.Resolver_toJavaObjects_4_SDTest$Person\","
                + "\"name\":\"Alice\","
                + "\"age\":30"
                + "}";

        // Parse the JSON into a JsonObject (a Map‑of‑Maps representation) instead of a concrete Java object.
        ReadOptions options = new ReadOptionsBuilder()
                .returnAsJsonObjects()   // ask JsonReader to give us JsonObject structures
                .build();

        Object parsed = JsonReader.jsonToJava(json, options);
        assertTrue("Parsed result should be a JsonObject", parsed instanceof JsonObject);
        JsonObject jsonObj = (JsonObject) parsed;

        // Resolve the JsonObject back into a concrete Java instance.
        Resolver resolver = new Resolver();
        Type targetType = Person.class;               // the expected root type
        Object result = resolver.toJavaObjects(jsonObj, targetType);

        // Verify that the result is a Person with the expected field values.
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person p = (Person) result;
        assertEquals("Alice", p.name);
        assertEquals(30, p.age);
    }
}
