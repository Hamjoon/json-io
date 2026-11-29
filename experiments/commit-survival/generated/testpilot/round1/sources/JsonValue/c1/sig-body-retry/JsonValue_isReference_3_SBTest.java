package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isReference()} method.
 *
 * The method simply returns {@code true} when the internal {@code refId}
 * field is non‑null and {@code false} otherwise.  Because {@code refId}
 * is a private field with no public mutator, the test uses reflection
 * to inject a value for the positive case.
 *
 * {@link JsonValue} is abstract, so we use the concrete {@link JsonObject}
 * subclass for instantiation.
 */
public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // ----- case 1: default JsonValue (refId == null) -----
        JsonValue empty = new JsonObject();   // concrete subclass
        assertFalse("isReference() should be false when refId is null", empty.isReference());

        // ----- case 2: manually set refId to a non‑null value -----
        JsonValue withRef = new JsonObject(); // concrete subclass

        // Use reflection to set the private 'refId' field.
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(withRef, "someRefId");

        assertTrue("isReference() should be true when refId is non‑null", withRef.isReference());
    }
}
