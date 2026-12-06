package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import sun.misc.Unsafe;

/**
 * Unit tests for {@link JsonValue}. Because {@code JsonValue} is abstract,
 * an instance is created via {@link Unsafe#allocateInstance(Class)} which
 * bypasses the constructor and does not require a concrete subclass.
 * The tests focus on the concrete behaviours defined in the abstract class.
 */
public class JsonValueTest {

    /**
     * Helper to obtain a usable {@link Unsafe} instance.
     */
    private static Unsafe getUnsafe() {
        try {
            Field f = Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            return (Unsafe) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to obtain Unsafe", e);
        }
    }

    /**
     * Creates a fresh {@code JsonValue} instance using Unsafe.
     */
    private JsonValue newJsonValue() {
        try {
            return (JsonValue) getUnsafe().allocateInstance(JsonValue.class);
        } catch (InstantiationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets a protected int field on the given JsonValue instance via reflection.
     */
    private void setIntField(JsonValue jv, String fieldName, int value) {
        try {
            Field f = JsonValue.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.setInt(jv, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets a protected long field on the given JsonValue instance via reflection.
     */
    private void setLongField(JsonValue jv, String fieldName, long value) {
        try {
            Field f = JsonValue.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.setLong(jv, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Sets a protected Object field on the given JsonValue instance via reflection.
     */
    private void setObjectField(JsonValue jv, String fieldName, Object value) {
        try {
            Field f = JsonValue.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(jv, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testDefaultState() {
        JsonValue jv = newJsonValue();

        // Default primitive values
        assertEquals(-1L, jv.getId());
        assertFalse(jv.isFinished());
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());
        assertNull(jv.getTarget());
        assertNull(jv.getJavaType());
        assertNull(jv.getJavaTypeName());

        // line and col default to 0 (int default)
        assertEquals(0, jv.getLine());
        assertEquals(0, jv.getCol());

        // hasId should be false for default -1
        assertFalse(jv.hasId());
    }

    @Test
    public void testLineAndColumnSettersViaReflection() {
        JsonValue jv = newJsonValue();

        setIntField(jv, "line", 42);
        setIntField(jv, "col", 7);

        assertEquals(42, jv.getLine());
        assertEquals(7, jv.getCol());
    }

    @Test
    public void testReferenceHandling() {
        JsonValue jv = newJsonValue();

        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        jv.setReferenceId(123L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(123L), jv.getReferenceId());

        // Changing reference id to another value
        jv.setReferenceId(456L);
        assertEquals(Long.valueOf(456L), jv.getReferenceId());
    }

    @Test
    public void testFinishedFlag() {
        JsonValue jv = newJsonValue();

        assertFalse(jv.isFinished());
        jv.setFinished();
        assertTrue(jv.isFinished());
    }

    @Test
    public void testTargetAndJavaTypePropagation() {
        JsonValue jv = newJsonValue();

        // Setting a null target should not change javaType
        jv.setTarget(null);
        assertNull(jv.getTarget());
        assertNull(jv.getJavaType());

        // Setting a non‑null target should set both target and javaType
        String sample = "sample";
        jv.setTarget(sample);
        assertSame(sample, jv.getTarget());
        assertEquals(String.class, jv.getJavaType());

        // javaTypeName should reflect the concrete class name
        assertEquals(String.class.getName(), jv.getJavaTypeName());
    }

    @Test
    public void testSetFinishedTarget() {
        JsonValue jv = newJsonValue();

        Integer value = 99;
        Object returned = jv.setFinishedTarget(value, true);
        assertSame(value, returned);
        assertSame(value, jv.getTarget());
        assertEquals(Integer.class, jv.getJavaType());
        assertTrue(jv.isFinished());
    }

    @Test
    public void testJavaTypeAndHintTypeLogic() {
        JsonValue jv = newJsonValue();

        // Initially both are null
        assertNull(jv.getJavaType());

        // Set hint type only
        jv.setHintType(Double.class);
        assertEquals(Double.class, jv.getJavaType());

        // Set java type; hint should stay unchanged but getJavaType returns javaType
        jv.setJavaType(Float.class);
        assertEquals(Float.class, jv.getJavaType());
        // hint remains Double (internal check via reflection)
        try {
            Field hintField = JsonValue.class.getDeclaredField("hintType");
            hintField.setAccessible(true);
            assertEquals(Double.class, hintField.get(jv));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testIdManagementAndHasId() {
        JsonValue jv = newJsonValue();

        // Default id is -1
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        // Set id to 0 (still not valid)
        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId());

        // Set id to a positive value
        jv.setId(12345L);
        assertEquals(12345L, jv.getId());
        assertTrue(jv.hasId());
    }

    @Test
    public void testClearResetsRelevantFields() {
        JsonValue jv = newJsonValue();

        // Populate fields
        jv.setId(10L);
        jv.setReferenceId(5L);
        jv.setJavaType(String.class);
        // Clear
        jv.clear();

        // Verify reset
        assertEquals(-1L, jv.getId());
        assertNull(jv.getReferenceId());
        assertNull(jv.getJavaType());
    }

    @Test
    public void testGetJavaTypeNameWhenTypeIsNull() {
        JsonValue jv = newJsonValue();
        assertNull(jv.getJavaTypeName());

        // Set only hint type and verify name
        jv.setHintType(Long.class);
        assertEquals(Long.class.getName(), jv.getJavaTypeName());

        // Override with explicit java type
        jv.setJavaType(Integer.class);
        assertEquals(Integer.class.getName(), jv.getJavaTypeName());
    }

    @Test
    public void testStaticConstantValues() {
        // Verify that the public static constants match the expected strings.
        assertEquals("@keys", JsonValue.KEYS);
        assertEquals("@items", JsonValue.ITEMS);
        assertEquals("@id", JsonValue.ID);
        assertEquals("@ref", JsonValue.REF);
        assertEquals("@type", JsonValue.TYPE);
        assertEquals("@t", JsonValue.SHORT_TYPE);
        assertEquals("@e", JsonValue.SHORT_ITEMS);
        assertEquals("@k", JsonValue.SHORT_KEYS);
        assertEquals("@i", JsonValue.SHORT_ID);
        assertEquals("@r", JsonValue.SHORT_REF);
        assertEquals("value", JsonValue.VALUE);
    }

    // The abstract method isArray() cannot be invoked without a concrete subclass.
    // The test suite ensures that all other concrete behaviour is exercised.
}
