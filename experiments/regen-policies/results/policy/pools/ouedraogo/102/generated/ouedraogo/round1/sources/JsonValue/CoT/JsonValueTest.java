package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.util.TypeUtilities;
import org.junit.Test;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link JsonValue}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (basic behavior)</li>
 *   <li>Edge cases such as null arguments, duplicate type settings, Object.class handling</li>
 *   <li>Exception path when an unresolved generic {@link Type} is supplied to {@code setType}</li>
 *   <li>Deprecated API delegation</li>
 * </ul>
 */
public class JsonValueTest {

    /**
     * Minimal concrete implementation of the abstract {@link JsonValue}
     * used exclusively for testing.
     */
    private static class ConcreteJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Helper to create a {@link Type} that is a {@link java.lang.reflect.TypeVariable},
     * which triggers the unresolved‑type path in {@code setType}.
     */
    private static Type getUnresolvedTypeVariable() {
        // The anonymous subclass captures the generic type parameter T.
        class GenericHolder<T> {}
        Type genericSuperclass = GenericHolder.class.getGenericSuperclass(); // will be null
        // Instead, create a field with a generic type and read its generic type.
        class WithGeneric {
            public java.util.List<String> list;
        }
        try {
            return WithGeneric.class.getDeclaredField("list").getGenericType(); // ParameterizedType, resolved
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a true unresolved {@link TypeVariable} by inspecting a generic method.
     */
    private static Type getTrueUnresolvedTypeVariable() {
        class Dummy {
            public <T> void genericMethod(T param) {}
        }
        // Get the parameter type of genericMethod; it will be a TypeVariable.
        try {
            return Dummy.class.getDeclaredMethod("genericMethod", Object.class)
                    .getGenericParameterTypes()[0];
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Basic getter/setter tests
     * --------------------------------------------------------------------- */

    @Test
    public void testLineAndColumnAccessors() {
        ConcreteJsonValue jv = new ConcreteJsonValue();
        // Direct field access is not possible, but defaults are 0.
        assertEquals(0, jv.getLine());
        assertEquals(0, jv.getCol());
        // No public setters exist – only verify the getters return the default.
    }

    @Test
    public void testReferenceHandling() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        Long ref = 42L;
        jv.setReferenceId(ref);

        assertTrue(jv.isReference());
        assertEquals(ref, jv.getReferenceId());
        assertTrue(jv.isFinished()); // setReferenceId marks the value as finished
    }

    @Test
    public void testFinishedFlag() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        assertFalse(jv.isFinished());
        jv.setFinished();
        assertTrue(jv.isFinished());
    }

    @Test
    public void testSetTargetAndGetTarget() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        assertNull(jv.getTarget());

        String payload = "test";
        Object returned = jv.setTarget(payload);

        assertSame(payload, returned);
        assertSame(payload, jv.getTarget());
        // setTarget should also set the type to String.class
        assertEquals(String.class, jv.getRawType());
    }

    @Test
    public void testSetTargetWithNullDoesNotChangeType() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // Set an initial type
        jv.setTarget("initial");
        assertEquals(String.class, jv.getRawType());

        // Now set null – type must stay unchanged
        jv.setTarget(null);
        assertEquals(String.class, jv.getRawType());
        assertNull(jv.getTarget());
    }

    @Test
    public void testSetFinishedTarget() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        String obj = "finished";
        jv.setFinishedTarget(obj, true);
        assertTrue(jv.isFinished());
        assertSame(obj, jv.getTarget());

        jv.setFinishedTarget("notFinished", false);
        assertFalse(jv.isFinished());
        assertEquals("notFinished", jv.getTarget());
    }

    @Test
    public void testIdAndHasId() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());

        jv.setId(0L);
        assertEquals(0L, jv.getId());
        assertFalse(jv.hasId()); // 0 is not a valid id

        jv.setId(5L);
        assertEquals(5L, jv.getId());
        assertTrue(jv.hasId());
    }

    @Test
    public void testClearResetsState() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        jv.setId(10L);
        jv.setTarget("something");
        jv.setReferenceId(99L);

        // Ensure state is set
        assertTrue(jv.hasId());
        assertNotNull(jv.getTarget());
        assertTrue(jv.isReference());

        // Now clear
        jv.clear();

        assertEquals(-1L, jv.getId());
        assertFalse(jv.hasId());
        assertNull(jv.getTarget());
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());
        assertNull(jv.getType());
    }

    /* --------------------------------------------------------------------- *
     *  Type handling tests (setType, getRawType, getRawTypeName)
     * --------------------------------------------------------------------- */

    @Test
    public void testSetTypeBasicBehaviour() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // Setting null does nothing
        jv.setType(null);
        assertNull(jv.getType());

        // Setting a concrete class
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());
        assertEquals(String.class, jv.getRawType());
        assertEquals(String.class.getName(), jv.getRawTypeName());

        // Re‑setting with the same type must be a no‑op
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());

        // Setting Object.class when a concrete type already exists is ignored
        jv.setType(Object.class);
        assertEquals(String.class, jv.getType());

        // Setting a different concrete class replaces the previous type
        jv.setType(Integer.class);
        assertEquals(Integer.class, jv.getType());
        assertEquals(Integer.class, jv.getRawType());
    }

    @Test
    public void testSetTypeWithUnresolvedGenericThrowsException() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        Type unresolved = getTrueUnresolvedTypeVariable(); // a TypeVariable like T
        try {
            jv.setType(unresolved);
            fail("Expected JsonIoException due to unresolved type");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unresolved type"));
        }

        // After the exception the internal type must still be null
        assertNull(jv.getType());
    }

    /* --------------------------------------------------------------------- *
     *  Deprecated API delegation tests
     * --------------------------------------------------------------------- */

    @Test
    @SuppressWarnings("deprecation")
    public void testDeprecatedJavaTypeMethods() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // setJavaType delegates to setType
        jv.setJavaType(Double.class);
        assertEquals(Double.class, jv.getJavaType());
        assertEquals(Double.class.getName(), jv.getJavaTypeName());

        // getJavaTypeName is just a shortcut to raw type name
        assertEquals(Double.class.getName(), jv.getJavaTypeName());
    }

    /* --------------------------------------------------------------------- *
     *  Additional edge case: setting a resolved ParameterizedType
     * --------------------------------------------------------------------- */

    @Test
    public void testSetTypeWithResolvedParameterizedType() {
        ConcreteJsonValue jv = new ConcreteJsonValue();

        // java.util.List<String> is a resolved ParameterizedType
        Type listStringType = new java.lang.reflect.Type() {
            @Override
            public String getTypeName() {
                return "java.util.List<java.lang.String>";
            }
        };
        // The TypeUtilities.getRawClass will return List.class for such a type.
        // Since the dummy Type above does not implement ParameterizedType, we use
        // the actual reflective type from a field.
        class Dummy {
            public java.util.List<String> strings;
        }
        try {
            Type realListStringType = Dummy.class.getDeclaredField("strings").getGenericType();
            jv.setType(realListStringType);
            assertEquals(java.util.List.class, jv.getRawType());
            assertEquals(java.util.List.class.getName(), jv.getRawTypeName());
        } catch (NoSuchFieldException e) {
            fail("Reflection setup failed: " + e);
        }
    }
}
