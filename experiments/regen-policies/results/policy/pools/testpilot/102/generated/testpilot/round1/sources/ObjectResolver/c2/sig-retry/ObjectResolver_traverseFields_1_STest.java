package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Map;

/**
 * Tests for {@link ObjectResolver#traverseFields(JsonObject)}.
 *
 * The test creates a {@link JsonObject} that contains a nested {@link JsonObject}
 * and a simple value.  A custom {@link ObjectResolver} overrides the protected
 * {@code resolveObject} method so that we can verify that {@code traverseFields}
 * replaces the nested {@code JsonObject} with the object returned from
 * {@code resolveObject} while leaving non‑JsonObject values untouched.
 */
public class ObjectResolver_traverseFields_1_STest {

    @Test
    public void testTraverseFields() {
        // ----- arrange -------------------------------------------------------
        // a nested JsonObject that should be "resolved"
        JsonObject nested = new JsonObject();
        nested.put("inner", "data");

        // the parent JsonObject that will be passed to traverseFields
        JsonObject parent = new JsonObject();
        parent.put("nested", nested);          // JsonObject – should be resolved
        parent.put("simple", "plainValue");    // plain String – should stay unchanged

        // custom resolver that records the JsonObject it receives and returns a sentinel
        final JsonObject[] captured = new JsonObject[1];

        // ObjectResolver does not have a no‑arg constructor; we must supply the required
        // dependencies.  The default constructors of ReadOptions, ReferenceTracker and
        // Converter are sufficient for this test.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter) {
            @Override
            protected Object resolveObject(JsonObject jsonObj) {
                captured[0] = jsonObj;          // capture the argument for verification
                return "RESOLVED";              // sentinel value to replace the JsonObject
            }
        };

        // ----- act -----------------------------------------------------------
        resolver.traverseFields(parent);

        // ----- assert ---------------------------------------------------------
        // The nested JsonObject should have been replaced by the sentinel.
        assertEquals("RESOLVED", parent.get("nested"));

        // The simple value must be unchanged.
        assertEquals("plainValue", parent.get("simple"));

        // Verify that resolveObject was called exactly once with the expected JsonObject.
        assertNotNull("resolveObject should have been invoked", captured[0]);
        assertSame("The JsonObject passed to resolveObject must be the original nested object",
                nested, captured[0]);

        // Ensure that the parent map still contains exactly two entries.
        assertEquals("Parent JsonObject should still contain two entries", 2, parent.size());

        // And that the entry types are as expected.
        assertTrue(parent.get("nested") instanceof String);
        assertTrue(parent.get("simple") instanceof String);
    }
}
