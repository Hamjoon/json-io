package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SDTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // Default constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // ----- arrange -------------------------------------------------------
        // Build a JsonObject (actually a Map) that mimics the JSON structure.
        Map<String, Object> rawMap = new HashMap<>();
        rawMap.put("name", "Bob");
        rawMap.put("age", 42);
        JsonObject jsonObject = (JsonObject) rawMap;   // JsonObject is a Map alias in the library

        // Use default read options (no special configuration needed for this test)
        ReadOptions options = new ReadOptionsBuilder().build();

        // ----- act -----------------------------------------------------------
        // Convert the JsonObject to a concrete Person instance.
        Person person = JsonIo.toJava(jsonObject, options).asClass(Person.class);

        // ----- assert --------------------------------------------------------
        assertNotNull("Resulting Person should not be null", person);
        assertEquals("Bob", person.name);
        assertEquals(42, person.age);

        // ----- negative test -------------------------------------------------
        // Verify that a null JsonObject triggers the documented IllegalArgumentException.
        try {
            JsonIo.toJava(null, options);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
