package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.Injector;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_valueToTarget_13_STest {

    /**
     * Minimal concrete Resolver implementation needed for the test.
     * It supplies the required constructor arguments and provides a no‑op
     * implementation of the abstract {@code assignField} method.
     */
    private static class TestResolver extends Resolver {
        TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public void assignField(JsonObject json, Injector injector, Object target) {
            // No‑op – the test does not need any field assignment logic.
        }
    }

    @Test
    public void testValueToTarget() {
        // Use the concrete TestResolver defined above.
        Resolver resolver = new TestResolver();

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
