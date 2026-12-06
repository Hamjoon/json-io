package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonValue}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public (and package‑private) methods</li>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge‑cases and error handling (e.g. unresolved generic types)</li>
 *   <li>Deprecated API behaviour (still exercised for completeness)</li>
 * </ul>
 *
 * A minimal concrete subclass {@code DummyJsonValue} is defined inside the test
 * file because {@code JsonValue} is abstract.
 */
public class JsonValueTest {

    /** Minimal concrete implementation needed for testing the abstract class. */
    private static class DummyJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /** Helper to create a fresh instance for each test. */
    private DummyJsonValue newInstance() {
        return new DummyJsonValue();
    }

    /* ---------------------------------------------------------------------- */
    /*  getLine() / getCol() – use reflection to set the protected fields       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLineAndColumnAccessors() throws Exception {
        DummyJsonValue jv = newInstance();

        // Use reflection to set protected fields
        java.lang.reflect.Field lineField = JsonValue.class.getDeclaredField("line");
        java.lang.reflect.Field colField = JsonValue.class.getDeclaredField("col");
        lineField.setAccessible(true);
        colField.setAccessible(true);
        lineField.setInt(jv, 42);
        colField.setInt(jv, 7);

        assertEquals(42, jv.getLine());
        assertEquals(7, jv.getCol());
    }

    /* ---------------------------------------------------------------------- */
    /*  Reference handling (isReference, getReferenceId, setReferenceId)      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testReferenceIdLifecycle() {
        DummyJsonValue jv = newInstance();

        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        jv.setReferenceId(123L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(123L), jv.getReferenceId());
        assertTrue(jv.isFinished()); // setReferenceId marks the value as finished

        // Reset to non‑reference (null id) – still finished
        jv.setReferenceId(null);
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());
        assertTrue(jv.isFinished());
    }

    /* ---------------------------------------------------------------------- */
    /*  Finished flag handling                                                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testFinishedFlag() {
        DummyJsonValue jv = newInstance();

        assertFalse(jv.isFinished());
        jv.setFinished();
        assertTrue(jv.isFinished());

        // setFinishedTarget should honour the boolean argument
        jv.setFinishedTarget("payload", false);
        assertFalse(jv.isFinished());

        jv.setFinishedTarget("payload", true);
        assertTrue(jv.isFinished());
    }

    /* ---------------------------------------------------------------------- */
    /*  Target handling (setTarget, getTarget)                                 */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSetAndGetTarget() {
        DummyJsonValue jv = newInstance();

        String payload = "test-string";
        Object returned = jv.setTarget(payload);
        assertSame(payload, returned);
        assertSame(payload, jv.getTarget());
        // setTarget should also set the type to payload.getClass()
        assertEquals(String.class, jv.getRawType());

        // Setting a null target must not change the previously resolved type
        jv.setTarget(null);
        assertNull(jv.getTarget());
        assertEquals(String.class, jv.getRawType());
    }

    @Test
    public void testSetFinishedTarget() {
        DummyJsonValue jv = newInstance();

        Integer value = 99;
        jv.setFinishedTarget(value, true);
        assertTrue(jv.isFinished());
        assertEquals(value, jv.getTarget());
        assertEquals(Integer.class, jv.getRawType());

        jv.setFinishedTarget(value, false);
        assertFalse(jv.isFinished());
    }

    /* ---------------------------------------------------------------------- */
    /*  Type handling (setType, getType, getRawType, getRawTypeName)           */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSetTypeResolved() {
        DummyJsonValue jv = newInstance();

        jv.setType(String.class);
        assertEquals(String.class, jv.getRawType());
        assertEquals(String.class.getName(), jv.getRawTypeName());
        assertEquals(String.class, jv.getType());
    }

    @Test
    public void testSetTypeIdempotent() {
        DummyJsonValue jv = newInstance();

        jv.setType(Integer.class);
        // second call with the same type must be a no‑op and must not throw
        jv.setType(Integer.class);
        assertEquals(Integer.class, jv.getRawType());

        // also test the equals‑based shortcut
        Type same = Integer.class;
        jv.setType(same);
        assertEquals(Integer.class, jv.getRawType());
    }

    @Test
    public void testSetTypeObjectDoesNotOverrideExisting() {
        DummyJsonValue jv = newInstance();

        jv.setType(Double.class);
        // According to implementation, Object.class is ignored when a concrete type already exists
        jv.setType(Object.class);
        assertEquals(Double.class, jv.getRawType());
    }

    @Test(expected = JsonIoException.class)
    public void testSetTypeUnresolvedThrowsException() {
        DummyJsonValue jv = newInstance();

        // Obtain a TypeVariable – this is considered “unresolved” by TypeUtilities.hasUnresolvedType
        class Generic<T> { }
        TypeVariable<?> typeVar = Generic.class.getTypeParameters()[0];
        jv.setType(typeVar); // must throw JsonIoException
    }

    /* ---------------------------------------------------------------------- */
    /*  Id handling (getId, setId, hasId)                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIdManagement() {
        DummyJsonValue jv = newInstance();

        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId()); // zero is not a valid id

        jv.setId(42L);
        assertEquals(42L, jv.getId());
        assertTrue(jv.hasId());
    }

    /* ---------------------------------------------------------------------- */
    /*  clear() – package‑private; test that it resets state                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testClearResetsInternalState() {
        DummyJsonValue jv = newInstance();

        jv.setId(10L);
        jv.setReferenceId(5L);
        jv.setTarget("something");
        jv.setType(String.class);

        // invoke the package‑private clear()
        jv.clear();

        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());
        assertNull(jv.getReferenceId());
        assertNull(jv.getTarget());
        assertNull(jv.getType());
    }

    /* ---------------------------------------------------------------------- */
    /*  Deprecated API – still exercised for completeness                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testDeprecatedJavaTypeMethods() {
        DummyJsonValue jv = newInstance();

        // setJavaType delegates to setType
        jv.setJavaType(Long.class);
        assertEquals(Long.class, jv.getRawType());

        // getJavaType returns the raw class
        assertEquals(Long.class, jv.getJavaType());

        // getJavaTypeName returns the class name (deprecated)
        assertEquals(Long.class.getName(), jv.getJavaTypeName());
    }
}
