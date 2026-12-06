package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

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
        // Build a JSON string that matches the Person POJO.
        String json = "{\"name\":\"Alice\",\"age\":30}";

        // Use default read options (no special configuration needed for this test).
        ReadOptions options = new ReadOptionsBuilder().build();

        // ----- Act -----------------------------------------------------------
        // Convert the JSON string to a concrete Person instance.
        Person person = JsonIo.toJava(json, options).asClass(Person.class);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Resulting Person should not be null", person);
        assertEquals("Alice", person.name);
        assertEquals(30, person.age);

        // ----- Additional negative test ------------------------------------
        // Verify that a null JSON string triggers the documented IllegalArgumentException.
        try {
            JsonIo.toJava((String) null, options);
            fail("Expected IllegalArgumentException when jsonString is null");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
