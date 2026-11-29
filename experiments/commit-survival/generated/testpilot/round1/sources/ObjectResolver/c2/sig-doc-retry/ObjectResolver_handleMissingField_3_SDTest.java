package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the protected {@code handleMissingField} method of {@link ObjectResolver}.
 * The test creates a concrete subclass that exposes the method, invokes it with
 * two different kinds of missing‑field values and then verifies that the
 * internal list of recorded missing fields contains the expected entries.
 */
public class ObjectResolver_handleMissingField_3_SDTest {

    /**
     * Concrete subclass that makes the protected {@code handleMissingField}
     * method publicly accessible.  The constructor forwards {@code null}
     * arguments to the super‑constructor – the implementation of
     * {@code ObjectResolver} tolerates {@code null} for these collaborators
     * when the test only exercises {@code handleMissingField}.
     */
    private static class TestableResolver extends ObjectResolver {
        TestableResolver() {
            super(null, null, null); // ReadOptions, ReferenceTracker, Converter
        }

        void invokeHandleMissingField(JsonObject jsonObj, Object rhs, String missingField) {
            // call the protected method defined in ObjectResolver
            handleMissingField(jsonObj, rhs, missingField);
        }
    }

    @Test
    public void testHandleMissingField() throws Exception {
        // -----------------------------------------------------------------
        // Helper instance that exposes the protected method
        // -----------------------------------------------------------------
        TestableResolver resolver = new TestableResolver();

        // --------------------------------------------------------------
        // 1) Missing field whose value is a primitive (int)
        // --------------------------------------------------------------
        JsonObject jsonPrim = new JsonObject();
        jsonPrim.put("intField", 123);
        resolver.invokeHandleMissingField(jsonPrim, 123, "intField");

        // --------------------------------------------------------------
        // 2) Missing field whose value is a JsonObject that contains a @type
        // --------------------------------------------------------------
        JsonObject jsonTyped = new JsonObject();
        jsonTyped.put("@type", "java.lang.String");
        jsonTyped.put("value", "hello world");
        resolver.invokeHandleMissingField(jsonTyped, jsonTyped, "stringField");

        // --------------------------------------------------------------
        // Verify that the resolver recorded both missing‑field occurrences.
        // The internal collection is named "missingFields" in the current
        // implementation of ObjectResolver.  We access it via reflection
        // because it is not part of the public API.
        // --------------------------------------------------------------
        Field missingFieldList = ObjectResolver.class.getDeclaredField("missingFields");
        missingFieldList.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> recorded = (List<Object>) missingFieldList.get(resolver);

        assertNotNull("The internal missing‑field list should have been created", recorded);
        assertEquals("Two missing fields should have been recorded", 2, recorded.size());
    }
}
