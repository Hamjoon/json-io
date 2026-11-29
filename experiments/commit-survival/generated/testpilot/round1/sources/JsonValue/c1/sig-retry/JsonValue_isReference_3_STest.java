package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JsonValue_isReference_3_STest {

    /**
     * Helper concrete implementation of the abstract {@link JsonValue} class.
     * All abstract methods are given trivial implementations because the
     * test only cares about the {@code isReference()} behaviour.
     */
    private static final class DummyJsonValue extends JsonValue {
        @Override public boolean isObject()   { return false; }
        @Override public boolean isArray()    { return false; }
        @Override public boolean isString()  { return false; }
        @Override public boolean isNumber()   { return false; }
        @Override public boolean isBoolean()  { return false; }
        @Override public boolean isNull()     { return false; }

        @Override public Object getValue() { return null; }
        @Override public void setValue(Object v) { /* no‑op */ }
    }

    @Test
    public void testIsReference() throws Exception {
        // Create a JsonValue instance and force its internal reference flag to true
        JsonValue referenceValue = new DummyJsonValue();
        Field referenceField = JsonValue.class.getDeclaredField("reference");
        referenceField.setAccessible(true);
        referenceField.setBoolean(referenceValue, true);

        // The method should report true when the flag is set
        assertTrue("JsonValue.isReference() should return true when the internal reference flag is true",
                referenceValue.isReference());

        // Create another JsonValue instance and ensure its reference flag is false
        JsonValue nonReferenceValue = new DummyJsonValue();
        referenceField.setBoolean(nonReferenceValue, false);

        // The method should report false when the flag is not set
        assertFalse("JsonValue.isReference() should return false when the internal reference flag is false",
                nonReferenceValue.isReference());
    }
}
