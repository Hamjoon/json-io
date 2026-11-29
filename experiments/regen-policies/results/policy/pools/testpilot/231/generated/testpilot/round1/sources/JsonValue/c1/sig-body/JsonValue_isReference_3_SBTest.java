package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_isReference_3_SBTest {

    @Test
    public void testIsReference() throws Exception {
        // Create a JsonValue with default constructor (no refId set)
        JsonValue jsonValue = new JsonValue();
        // By default refId should be null, so isReference() must return false
        assertFalse("isReference() should be false when refId is null", jsonValue.isReference());

        // Use reflection to set the private 'refId' field to a non‑null value
        Field refIdField = JsonValue.class.getDeclaredField("refId");
        refIdField.setAccessible(true);
        refIdField.set(jsonValue, "someRefId");

        // Now isReference() should return true
        assertTrue("isReference() should be true when refId is non‑null", jsonValue.isReference());
    }
}
