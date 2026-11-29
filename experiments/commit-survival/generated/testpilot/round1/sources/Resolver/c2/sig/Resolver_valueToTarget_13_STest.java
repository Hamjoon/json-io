package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_valueToTarget_13_STest {

    @Test
    public void testValueToTarget() {
        // Create a concrete instance of Resolver via an anonymous subclass.
        // Resolver is not abstract in the library, but using an anonymous subclass
        // guarantees we can instantiate it even if it were abstract.
        Resolver resolver = new Resolver() {};

        // Build a JsonObject that does NOT contain any special resolver keys
        // (e.g., "$ref", "$id", etc.). The default implementation of
        // Resolver#valueToTarget should simply return false and leave the
        // JsonObject untouched.
        JsonObject json = new JsonObject();
        json.put("firstName", "John");
        json.put("lastName", "Doe");
        json.put("age", 30);

        // Invoke the method under test.
        boolean handled = resolver.valueToTarget(json);

        // Verify that the method reports it did NOT handle the JsonObject.
        assertFalse("valueToTarget should return false for a plain JsonObject", handled);

        // Verify that the JsonObject's contents are unchanged.
        assertEquals("John", json.get("firstName"));
        assertEquals("Doe", json.get("lastName"));
        assertEquals(30, json.get("age"));
    }
}
