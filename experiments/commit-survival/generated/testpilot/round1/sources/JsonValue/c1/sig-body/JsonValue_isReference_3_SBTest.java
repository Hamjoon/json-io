package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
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
 */
public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // ----- case 1: default JsonValue (refId == null) -----
        JsonValue empty = new JsonValue();
        assertFalse("isReference() should be false when refId is null", empty.isReference());

        // ----- case 2: manually set refId to a non‑null value -----
        JsonValue withRef = new JsonValue();

        // Use reflection to set the private 'refId' field.
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(withRef, "someRefId");

        assertTrue("isReference() should be true when refId is non‑null", withRef.isReference());
    }
}
