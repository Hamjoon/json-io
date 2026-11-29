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

        // Default constructor required by JsonIo
        public Person() {}
    }

    @Test
    public void testToJava() {
        // ----- arrange -------------------------------------------------------
        // Build a JsonObject that mimics the JSON structure.
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("name", "Bob");
        jsonObject.put("age", 42);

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
            JsonIo.toJava((JsonObject) null, options);
            fail("Expected IllegalArgumentException when jsonObject is null");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
