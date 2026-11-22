package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonValue}.
 *
 * The tests cover:
 * <ul>
 *   <li>Simple getters / setters (line/col, id, reference handling, finished flag)</li>
 *   <li>Target handling and automatic type assignment</li>
 *   <li>Type resolution logic including cache behaviour and handling of unresolved types</li>
 *   <li>Raw‑type helpers and their null‑handling</li>
 *   <li>Deprecated APIs (they delegate to the new ones)</li>
 *   <li>State reset via {@code clear()}</li>
 * </ul>
 *
 * A concrete minimal subclass {@code TestJsonValue} is defined inside the test file
 * because {@code JsonValue} is abstract and only requires an implementation of {@code isArray()}.
 */
public class JsonValueTest {

    /** Minimal concrete implementation used by all tests. */
    private static class TestJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /** Helper to obtain a TypeVariable (unresolved generic type) for testing. */
    private static class GenericHolder<T> {
        // No body needed – we only need the generic type parameter.
    }

    @Test
    public void testLineAndColumnAccessors() {
        TestJsonValue jv = new TestJsonValue();
        // Use reflection to set the protected fields (allowed in tests)
        setField(jv, "line", 12);
        setField(jv, "col", 34);
        assertEquals(12, jv.getLine());
        assertEquals(34, jv.getCol());
    }

    @Test
    public void testReferenceHandling() {
        TestJsonValue jv = new TestJsonValue();
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        jv.setReferenceId(99L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(99L), jv.getReferenceId());
        // Setting a reference also marks the value as finished
        assertTrue(jv.isFinished());
    }

    @Test
    public void testFinishedFlag() {
        TestJsonValue jv = new TestJsonValue();
        assertFalse(jv.isFinished());

        jv.setFinished();
        assertTrue(jv.isFinished());

        // reset via clear and verify flag cleared
        jv.clear();
        assertFalse(jv.isFinished());
    }

    @Test
    public void testSetTargetAndAutomaticTypeAssignment() {
        TestJsonValue jv = new TestJsonValue();
        String payload = "test";
        jv.setTarget(payload);

        assertSame(payload, jv.getTarget());
        // The type should now be String.class
        assertEquals(String.class, jv.getType());
        assertEquals(String.class, jv.getRawType());
        assertEquals(String.class.getName(), jv.getRawTypeName());
    }

    @Test
    public void testSetFinishedTargetTogglesFinishedFlag() {
        TestJsonValue jv = new TestJsonValue();

        // case 1: finished = true
        jv.setFinishedTarget("abc", true);
        assertTrue(jv.isFinished());
        assertEquals("abc", jv.getTarget());

        // case 2: finished = false (reset first)
        jv.clear();
        jv.setFinishedTarget(123, false);
        assertFalse(jv.isFinished());
        assertEquals(123, jv.getTarget());
    }

    @Test
    public void testSetTypeResolutionCacheAndObjectClassSpecialCase() {
        TestJsonValue jv = new TestJsonValue();

        // First set to a resolved type (Integer). Cache entry will be created.
        jv.setType(Integer.class);
        assertEquals(Integer.class, jv.getType());

        // Second call with the same type should hit the cache and not throw.
        jv.setType(Integer.class);
        assertEquals(Integer.class, jv.getType());

        // Setting to Object.class when a type is already present must be ignored.
        jv.setType(Object.class);
        assertEquals(Integer.class, jv.getType());
    }

    @Test(expected = JsonIoException.class)
    public void testSetTypeRejectsUnresolvedType() {
        TestJsonValue jv = new TestJsonValue();

        // Obtain a TypeVariable (unresolved generic) from a generic class.
        TypeVariable<?>[] vars = GenericHolder.class.getTypeParameters();
        assertThat(vars, not(emptyArray()));
        Type unresolved = vars[0]; // represents T

        // This should throw JsonIoException because the type is unresolved.
        jv.setType(unresolved);
    }

    @Test
    public void testRawTypeHelpersWhenTypeIsNull() {
        TestJsonValue jv = new TestJsonValue();

        // No type has been set yet.
        assertNull(jv.getType());
        assertNull(jv.getRawType());
        assertNull(jv.getRawTypeName());

        // getJavaTypeName() uses getRawType() – it will throw NPE if we call it directly,
        // but the method is deprecated and not used in production. We verify it behaves
        // the same as getRawType().getName() when type is present.
        jv.setType(String.class);
        assertEquals(String.class.getName(), jv.getJavaTypeName());
    }

    @Test
    public void testIdAndHasIdLogic() {
        TestJsonValue jv = new TestJsonValue();

        // default id = -1, hasId should be false
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        // id = 0 is also considered invalid
        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId());

        // any positive id is valid
        jv.setId(42L);
        assertEquals(42L, jv.getId());
        assertTrue(jv.hasId());
    }

    @Test
    public void testClearResetsState() {
        TestJsonValue jv = new TestJsonValue();
        jv.setId(10L);
        jv.setReferenceId(5L);
        jv.setTarget("foo");
        jv.setFinished();

        // verify state is populated
        assertTrue(jv.hasId());
        assertTrue(jv.isReference());
        assertEquals("foo", jv.getTarget());
        assertTrue(jv.isFinished());

        // now clear
        jv.clear();

        // id reset to -1, reference cleared, target cleared, type cleared, finished flag cleared
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());
        assertNull(jv.getTarget());
        assertNull(jv.getType());
        assertFalse(jv.isFinished());
    }

    @Test
    public void testDeprecatedMethodsDelegateCorrectly() {
        TestJsonValue jv = new TestJsonValue();

        // setJavaType delegates to setType
        jv.setJavaType(String.class);
        assertEquals(String.class, jv.getType());

        // getJavaType delegates to getRawType
        assertEquals(String.class, jv.getJavaType());

        // getJavaTypeName delegates to getRawType().getName()
        assertEquals(String.class.getName(), jv.getJavaTypeName());
    }

    /** Utility that uses reflection to set a protected field for testing purposes. */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field f = JsonValue.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
