package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

/**
 * Unit tests for {@link JsonValue}.
 *
 * The tests cover all public (and package‑private) behaviours of the abstract class
 * by using a small concrete subclass defined in this file.
 */
public class JsonValueTest {

    /** Simple concrete implementation of {@link JsonValue} for testing purposes. */
    static class ConcreteJsonValue extends JsonValue {
        ConcreteJsonValue() { }

        ConcreteJsonValue(int line, int col) {
            this.line = line;
            this.col = col;
        }

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /** Helper generic class to obtain a {@link TypeVariable} (an unresolved type). */
    static class GenericHolder<T> { }

    /* ---------------------------------------------------------------------- */
    @Test
    public void testReferenceHandling() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // initially not a reference
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        // set a reference id
        jv.setReferenceId(42L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(42L), jv.getReferenceId());

        // setting a reference also marks the value as finished
        assertTrue(jv.isFinished());
    }

    @Test
    public void testFinishedFlagManipulation() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        assertFalse(jv.isFinished());

        // explicit setFinished
        jv.setFinished();
        assertTrue(jv.isFinished());

        // setFinishedTarget with isFinished = false
        jv.setFinishedTarget("payload", false);
        assertFalse(jv.isFinished());

        // setFinishedTarget with isFinished = true
        jv.setFinishedTarget("payload", true);
        assertTrue(jv.isFinished());
    }

    @Test
    public void testSetTargetUpdatesType() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        Integer value = 123;
        jv.setTarget(value);
        assertSame(value, jv.getTarget());
        assertEquals(Integer.class, jv.getType());
        assertEquals("java.lang.Integer", jv.getRawTypeName());

        // Setting a null target must not change the stored type
        jv.setTarget(null);
        assertNull(jv.getTarget());
        assertEquals(Integer.class, jv.getType());
    }

    @Test
    public void testSetTypeResolvesAndCaching() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // First set – resolved type (String) should be accepted
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());

        // Second set with same type – should be a no‑op, not throw
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());

        // Attempt to downgrade to Object.class when a concrete type is already set – must be ignored
        jv.setType(Object.class);
        assertEquals(String.class, jv.getType());
    }

    @Test
    public void testSetTypeUnresolvedThrows() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // Obtain a TypeVariable (unresolved generic type)
        TypeVariable<?> tv = GenericHolder.class.getTypeParameters()[0];
        assertNotNull(tv);

        try {
            jv.setType(tv);
            fail("Expected JsonIoException for unresolved type");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), containsString("Unresolved type"));
        }
    }

    @Test
    public void testRawTypeAndName() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        jv.setType(java.util.ArrayList.class);
        assertEquals(java.util.ArrayList.class, jv.getRawType());
        assertEquals("java.util.ArrayList", jv.getRawTypeName());
    }

    @Test
    public void testIdHandling() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // default id is -1 → no id
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        // id = 0 is still considered “no id”
        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId());

        // positive id is valid
        jv.setId(7L);
        assertEquals(7L, jv.getId());
        assertTrue(jv.hasId());
    }

    @Test
    public void testClearResetsState() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // Populate fields
        jv.setId(10L);
        jv.setReferenceId(5L);
        jv.setTarget("data");
        jv.setFinished();

        // Verify they are set
        assertTrue(jv.hasId());
        assertTrue(jv.isReference());
        assertEquals("data", jv.getTarget());
        assertTrue(jv.isFinished());

        // Clear and verify reset
        jv.clear();
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());
        assertNull(jv.getReferenceId());
        assertFalse(jv.isReference());
        assertNull(jv.getTarget());
        assertNull(jv.getType());
    }

    @Test
    public void testDeprecatedJavaTypeMethods() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // setJavaType (deprecated) should delegate to setType
        jv.setJavaType(java.util.HashMap.class);
        assertEquals(java.util.HashMap.class, jv.getType());

        // getJavaType (deprecated) should return the raw class
        assertEquals(java.util.HashMap.class, jv.getJavaType());

        // getJavaTypeName (deprecated) should return the class name
        assertEquals("java.util.HashMap", jv.getJavaTypeName());
    }

    @Test
    public void testLineAndColumnTracking() {
        ConcreteJsonValue jv = new ConcreteJsonValue(12, 34);
        assertEquals(12, jv.getLine());
        assertEquals(34, jv.getCol());
    }
}
