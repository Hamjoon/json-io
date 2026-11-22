package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.util.TypeUtilities;
import org.junit.Test;

import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class JsonValueTest {

    /**
     * Minimal concrete implementation of {@link JsonValue} used only for testing.
     */
    private static final class DummyJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    @Test
    public void testLineAndColumnDefaults() {
        JsonValue v = new DummyJsonValue();
        assertEquals("Default line should be 0", 0, v.getLine());
        assertEquals("Default column should be 0", 0, v.getCol());
    }

    @Test
    public void testReferenceHandling() {
        JsonValue v = new DummyJsonValue();

        assertFalse("Initially not a reference", v.isReference());
        assertNull("Reference id should be null initially", v.getReferenceId());

        v.setReferenceId(42L);
        assertTrue("After setReferenceId should be a reference", v.isReference());
        assertEquals(Long.valueOf(42L), v.getReferenceId());

        // setReferenceId also marks the value as finished
        assertTrue("setReferenceId should also mark finished", v.isFinished());
    }

    @Test
    public void testFinishedFlag() {
        JsonValue v = new DummyJsonValue();

        assertFalse("Initially not finished", v.isFinished());
        v.setFinished();
        assertTrue("After setFinished should be finished", v.isFinished());
    }

    @Test
    public void testSetTargetAndTypePropagation() {
        JsonValue v = new DummyJsonValue();

        // setTarget with null does not change type
        v.setTarget(null);
        assertNull("Type should stay null when target is null", v.getType());

        // setTarget with a concrete object should set both target and type
        String payload = "hello";
        v.setTarget(payload);
        assertSame("Target should be the object we set", payload, v.getTarget());
        assertEquals("Type should be String.class", String.class, v.getRawType());

        // setTarget again with same class should not change internal state
        String other = "world";
        v.setTarget(other);
        assertSame("Target should be replaced", other, v.getTarget());
        assertEquals("Type should still be String.class", String.class, v.getRawType());
    }

    @Test
    public void testSetFinishedTarget() {
        JsonValue v = new DummyJsonValue();

        Integer number = 123;
        v.setFinishedTarget(number, true);
        assertTrue("Finished flag should be true", v.isFinished());
        assertEquals(number, v.getTarget());
        assertEquals(Integer.class, v.getRawType());

        // now set finished flag to false via another call
        v.setFinishedTarget(number, false);
        assertFalse("Finished flag should be false after second call", v.isFinished());
    }

    @Test
    public void testIdHandlingAndHasId() {
        JsonValue v = new DummyJsonValue();

        assertEquals("Default id should be -1", -1L, v.getId());
        assertFalse("hasId should be false for default id", v.hasId());

        v.setId(0L);
        assertEquals(0L, v.getId());
        assertFalse("hasId should be false for id == 0", v.hasId());

        v.setId(5L);
        assertEquals(5L, v.getId());
        assertTrue("hasId should be true for positive id", v.hasId());
    }

    @Test
    public void testClearResetsState() {
        JsonValue v = new DummyJsonValue();

        v.setId(10L);
        v.setTarget("test");
        v.setReferenceId(99L);

        v.clear();

        assertEquals("After clear id should be -1", -1L, v.getId());
        assertNull("After clear type should be null", v.getType());
        assertNull("After clear refId should be null", v.getReferenceId());
    }

    @Test
    public void testSetTypeCachingAndResolution() {
        JsonValue v = new DummyJsonValue();

        // First set to a resolvable type (String.class). This should succeed.
        v.setType(String.class);
        assertEquals(String.class, v.getRawType());

        // Setting the same type again should be a no‑op and not throw.
        v.setType(String.class);
        assertEquals(String.class, v.getRawType());

        // Setting Object.class when a concrete type is already present should be ignored.
        v.setType(Object.class);
        assertEquals(String.class, v.getRawType());

        // Now test the unresolved‑type path.
        TypeVariable<?>[] typeParams = GenericHolder.class.getTypeParameters();
        Type unresolved = typeParams[0]; // This is a TypeVariable (unresolved)

        try {
            v.setType(unresolved);
            fail("Expected JsonIoException for unresolved type");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unresolved type"));
        }

        // The cache should now contain both String.class (resolved) and the unresolved TypeVariable.
        // Verify that a second attempt with the same unresolved type still throws without recomputing.
        try {
            v.setType(unresolved);
            fail("Second attempt should also throw JsonIoException");
        } catch (JsonIoException ignored) {
        }
    }

    @Test
    public void testRawTypeAndRawTypeName() {
        JsonValue v = new DummyJsonValue();

        // No type set yet
        assertNull("Raw type name should be null when type is null", v.getRawTypeName());

        // After setting a target, raw type information is available
        v.setTarget(123);
        assertEquals(Integer.class, v.getRawType());
        assertEquals(Integer.class.getName(), v.getRawTypeName());
    }

    @Test
    public void testDeprecatedMethodsBehaviour() {
        JsonValue v = new DummyJsonValue();

        v.setTarget("deprecated");
        // getJavaTypeName should delegate to getRawTypeName
        assertEquals(v.getRawTypeName(), v.getJavaTypeName());

        // getJavaType should delegate to getRawType
        assertEquals(v.getRawType(), v.getJavaType());

        // setJavaType should behave like setType
        v.setJavaType(Double.class);
        assertEquals(Double.class, v.getRawType());
    }

    /**
     * Helper generic class used only to obtain a {@link TypeVariable} for testing unresolved types.
     */
    private static class GenericHolder<T> {
        // No members needed.
    }
}
