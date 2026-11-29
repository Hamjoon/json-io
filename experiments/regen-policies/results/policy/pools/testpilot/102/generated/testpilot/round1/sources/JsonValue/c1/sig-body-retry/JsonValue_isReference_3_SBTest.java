package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#isReference()}.
 */
public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // Create a concrete JsonValue (JsonObject) with no reference id – should report false.
        JsonValue jsonValue = new JsonObject();
        assertFalse("isReference() should be false when refId is null", jsonValue.isReference());

        // Use reflection to inject a non‑null refId.
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, "someRefId");

        // Now isReference() must return true.
        assertTrue("isReference() should be true when refId is non‑null", jsonValue.isReference());
    }
}
