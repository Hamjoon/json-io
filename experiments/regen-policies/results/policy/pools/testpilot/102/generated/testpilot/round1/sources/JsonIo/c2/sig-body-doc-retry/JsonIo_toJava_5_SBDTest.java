package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SBDTest {

    // Simple POJO used for the conversion test
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // 1️⃣ Parse a JSON string into a JsonObject (which implements Map) using the "returnAsJsonObjects" option
        String json = "{\"name\":\"Alice\",\"age\":30}";
        ReadOptions mapOptions = new ReadOptionsBuilder()
                .returnAsJsonObjects()
                .build();

        // The call returns a JsonObject representation of the JSON
        JsonObject jsonObject = JsonIo.toJava(json, mapOptions)
                .asClass(JsonObject.class);

        // Verify that the JsonObject contains the expected entries
        assertEquals("Alice", jsonObject.get("name"));
        assertEquals(30, ((Number) jsonObject.get("age")).intValue());

        // 2️⃣ Convert the JsonObject to a concrete Java object
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        Person person = JsonIo.toJava(jsonObject, readOptions)
                .asClass(Person.class);

        // Verify that the resulting Person instance has the correct field values
        assertNotNull(person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);
    }
}
