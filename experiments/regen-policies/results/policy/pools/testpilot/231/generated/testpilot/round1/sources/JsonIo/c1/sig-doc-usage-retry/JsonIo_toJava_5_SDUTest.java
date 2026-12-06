package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonIo_toJava_5_SDUTest {

    /** Simple POJO used for the conversion test. */
    public static class Person {
        public String name;
        public int age;

        // No‑arg constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // ------------------------------------------------------------
        // 1. Build a JsonObject (Map) that contains the @type metadata
        //    required by JsonIo to know which class to instantiate.
        // ------------------------------------------------------------
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("@type", Person.class.getName()); // type hint
        jsonMap.put("name", "Alice");
        jsonMap.put("age", 42);

        // Convert the Map into a JsonObject – the type expected by JsonIo.
        JsonObject jsonObject = new JsonObject();
        jsonObject.putAll(jsonMap);

        // ------------------------------------------------------------
        // 2. Convert the JsonObject back to a Java object using the
        //    overload that accepts a JsonObject and ReadOptions.
        // ------------------------------------------------------------
        ReadOptions options = new ReadOptionsBuilder().build();
        Person result = JsonIo.toJava(jsonObject, options).asClass(Person.class);

        // ------------------------------------------------------------
        // 3. Verify that the fields were correctly populated.
        // ------------------------------------------------------------
        assertNotNull("Resulting Person should not be null", result);
        assertEquals("Alice", result.name);
        assertEquals(42, result.age);

        // ------------------------------------------------------------
        // 4. Verify that passing a null JsonObject throws the expected
        //    IllegalArgumentException.
        // ------------------------------------------------------------
        try {
            // Cast null to JsonObject to select the correct overload.
            JsonIo.toJava((JsonObject) null, options);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException e) {
            // expected exception – test passes
            assertEquals("jsonObject is null", e.getMessage());
        }
    }
}
