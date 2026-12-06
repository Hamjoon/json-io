package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() { }
    }

    @Test
    public void testToJava() {
        // Build a JsonObject that represents a Person instance
        JsonObject jsonMap = new JsonObject();
        jsonMap.put("name", "Alice");
        jsonMap.put("age", 30);

        // Use default read options (no special configuration)
        ReadOptions options = new ReadOptionsBuilder().build();

        // Convert the JsonObject to a Person via the builder returned by JsonIo.toJava
        Person result = JsonIo.toJava(jsonMap, options).asClass(Person.class);

        // Verify that the fields were correctly populated
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }
}
