package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import java.lang.reflect.Type;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonValueTest {

    /**
     * Minimal concrete implementation of JsonValue for testing purposes.
     */
    private static class DummyJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Helper generic class used to obtain a TypeVariable (unresolved type) for testing.
     */
    private static class GenericHolder<T> {
        // no members needed
    }

    @Test
    public void testLineAndColumnDefaults() {
        JsonValue jv = new DummyJsonValue();
        assertEquals("Default line should be 0", 0, jv.getLine());
        assertEquals("Default column should be 0", 0, jv.getCol());
    }

    @Test
    public void testReferenceHandling() {
        JsonValue jv = new DummyJsonValue();

        // initially not a reference
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        // set reference id
        jv.setReferenceId(42L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(42L), jv.getReferenceId());
        assertTrue("Setting a reference id must also mark the value as finished", jv.isFinished());
    }

    @Test
    public void testFinishedFlag() {
        JsonValue jv = new DummyJsonValue();

        assertFalse(jv.isFinished());
        jv.setFinished();
        assertTrue(jv.isFinished());

        // setFinishedTarget should honour the passed flag
        jv.setFinishedTarget("test", false);
        assertFalse(jv.isFinished());

        jv.setFinishedTarget("test", true);
        assertTrue(jv.isFinished());
    }

    @Test
    public void testTargetAndTypeSetting() {
        JsonValue jv = new DummyJsonValue();

        // initially null target and type
        assertNull(jv.getTarget());
        assertNull(jv.getType());

        // set a concrete target
        String target = "hello";
        jv.setTarget(target);
        assertSame(target, jv.getTarget());
        assertEquals(String.class, jv.getRawType());

        // setting a null target should not change the previously set type
        jv.setTarget(null);
        assertNull(jv.getTarget());
        assertEquals(String.class, jv.getRawType());

        // setFinishedTarget with a new target and finished flag
        Integer intTarget = 123;
        jv.setFinishedTarget(intTarget, true);
        assertSame(intTarget, jv.getTarget());
        assertEquals(Integer.class, jv.getRawType());
        assertTrue(jv.isFinished());
    }

    @Test
    public void testSetTypeCachingAndResolution() {
        JsonValue jv = new DummyJsonValue();

        // first set a resolved type (String) – should be cached and accepted
        jv.setType(String.class);
        assertEquals(String.class, jv.getRawType());

        // setting the same type again must be a no‑op (no exception)
        jv.setType(String.class);
        assertEquals(String.class, jv.getRawType());

        // setting Object.class when a concrete type is already stored must be ignored
        jv.setType(Object.class);
        assertEquals(String.class, jv.getRawType());

        // now test an unresolved generic type – should throw JsonIoException
        Type unresolved = GenericHolder.class.getTypeParameters()[0]; // T
        JsonValue jv2 = new DummyJsonValue();
        try {
            jv2.setType(unresolved);
            fail("Expected JsonIoException for unresolved type");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Unresolved type"));
        }

        // after the exception the type must still be null
        assertNull(jv2.getType());
    }

    @Test
    public void testRawTypeAndNameHelpers() {
        JsonValue jv = new DummyJsonValue();

        // with no type set, raw type name should be null
        assertNull(jv.getRawTypeName());

        // set a concrete type
        jv.setType(List.class);
        assertEquals(List.class, jv.getRawType());
        assertEquals(List.class.getName(), jv.getRawTypeName());

        // verify deprecated helper returns the same name
        assertEquals(jv.getRawTypeName(), jv.getJavaTypeName());
    }

    @Test
    public void testIdHandling() {
        JsonValue jv = new DummyJsonValue();

        // default id is -1 and hasId() must be false
        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        // set a valid id (>0)
        jv.setId(5L);
        assertEquals(5L, jv.getId());
        assertTrue(jv.hasId());

        // id of 0 is not considered valid
        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId());

        // negative ids are also invalid
        jv.setId(-10L);
        assertEquals(-10L, jv.getId());
        assertFalse(jv.hasId());
    }

    @Test
    public void testClearResetsState() {
        JsonValue jv = new DummyJsonValue();

        // populate fields
        jv.setId(10L);
        jv.setReferenceId(20L);
        jv.setTarget("payload");
        assertTrue(jv.hasId());
        assertTrue(jv.isReference());
        assertNotNull(jv.getTarget());

        // clear should reset id, type and refId only
        jv.clear();

        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());
        assertNull(jv.getReferenceId());
        assertFalse(jv.isReference());

        // target and finished flag are *not* cleared by clear()
        assertEquals("payload", jv.getTarget());
        // type is cleared, so raw type should be null
        assertNull(jv.getRawType());
    }

    @Test
    public void testDeprecatedJavaTypeMethods() {
        JsonValue jv = new DummyJsonValue();

        // set a type via the deprecated setter
        jv.setJavaType(String.class);
        assertEquals(String.class, jv.getRawType());

        // getJavaType should delegate to getRawType()
        assertEquals(String.class, jv.getJavaType());

        // getJavaTypeName should delegate to getRawType().getName()
        assertEquals(String.class.getName(), jv.getJavaTypeName());
    }
}
