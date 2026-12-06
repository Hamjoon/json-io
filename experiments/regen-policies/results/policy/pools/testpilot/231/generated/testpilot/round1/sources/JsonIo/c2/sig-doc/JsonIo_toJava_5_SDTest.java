package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // ----- Arrange -------------------------------------------------------
        // Build a JsonObject representation (a Map) that matches the Person POJO.
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("name", "Alice");
        jsonMap.put("age", 30);

        // Use default read options (no special configuration needed for this test).
        ReadOptions options = new ReadOptionsBuilder().build();

        // ----- Act -----------------------------------------------------------
        // Convert the JsonObject to a concrete Person instance.
        Person person = JsonIo.toJava(jsonMap, options).asClass(Person.class);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Resulting Person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // ----- Additional negative test ------------------------------------
        // Verify that a null JsonObject triggers the documented IllegalArgumentException.
        try {
            JsonIo.toJava(null, options);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
