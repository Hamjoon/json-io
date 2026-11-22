package com.cedarsoftware.io;

import com.cedarsoftware.util.TypeUtilities;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class JsonValueTest {

    /** Simple concrete subclass of the abstract JsonValue for testing purposes. */
    private static class TestJsonValue extends JsonValue {
        @Override
        public boolean isArray() {
            return false;
        }
    }

    /** Helper to obtain a TypeVariable (unresolved generic type) for edge‑case testing. */
    private static class GenericHolder<T> { }

    /** -----------------------------------------------------------------------
     *  List of public methods extracted from JsonValue (including signatures)
     *  -----------------------------------------------------------------------
     *  int getLine()
     *  int getCol()
     *  boolean isReference()
     *  Long getReferenceId()
     *  void setReferenceId(Long id)
     *  boolean isFinished()
     *  void setFinished()
     *  Object setTarget(Object target)
     *  Object setFinishedTarget(Object o, boolean isFinished)
     *  Object getTarget()
     *  boolean isArray()
     *  Type getType()
     *  void setType(Type type)
     *  Class<?> getRawType()
     *  String getRawTypeName()
     *  long getId()
     *  void setId(long id)
     *  boolean hasId()
     *  void clear()
     *  @Deprecated String getJavaTypeName()
     *  @Deprecated void setJavaType(Class<?> type)
     *  @Deprecated Class<?> getJavaType()
     *  -----------------------------------------------------------------------
     */

    /** --------------------------- Basic functionality tests --------------------------- */

    @Test
    public void testDefaultLineAndColAreZero() {
        JsonValue jv = new TestJsonValue();
        assertEquals(0, jv.getLine());
        assertEquals(0, jv.getCol());
    }

    @Test
    public void testReferenceHandling() {
        JsonValue jv = new TestJsonValue();
        assertFalse(jv.isReference());
        assertNull(jv.getReferenceId());

        jv.setReferenceId(42L);
        assertTrue(jv.isReference());
        assertEquals(Long.valueOf(42L), jv.getReferenceId());
        // setReferenceId also marks the value as finished
        assertTrue(jv.isFinished());
    }

    @Test
    public void testFinishedFlag() {
        JsonValue jv = new TestJsonValue();
        assertFalse(jv.isFinished());

        jv.setFinished();
        assertTrue(jv.isFinished());
    }

    @Test
    public void testSetTargetUpdatesTargetAndType() {
        JsonValue jv = new TestJsonValue();
        String payload = "sample";

        Object returned = jv.setTarget(payload);
        assertSame(payload, returned);
        assertSame(payload, jv.getTarget());
        assertEquals(String.class, jv.getRawType());
        assertEquals(String.class.getName(), jv.getRawTypeName());
    }

    @Test
    public void testSetFinishedTargetSetsFinishedFlagAndTarget() {
        JsonValue jv = new TestJsonValue();
        Integer payload = 123;

        Object returned = jv.setFinishedTarget(payload, true);
        assertSame(payload, returned);
        assertTrue(jv.isFinished());
        assertSame(payload, jv.getTarget());
        assertEquals(Integer.class, jv.getRawType());
    }

    @Test
    public void testIdAndHasIdLogic() {
        JsonValue jv = new TestJsonValue();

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
        JsonValue jv = new TestJsonValue();
        jv.setId(10L);
        jv.setReferenceId(99L);
        jv.setTarget("something");
        jv.setFinished();

        jv.clear();

        assertEquals(-1L, jv.getId());
        assertNull(jv.getReferenceId());
        assertNull(jv.getTarget());
        assertNull(jv.getType());
        assertFalse(jv.isFinished());
    }

    @Test
    public void testDeprecatedMethodsDelegateCorrectly() {
        JsonValue jv = new TestJsonValue();
        jv.setTarget("deprecated-test");

        // getJavaTypeName() should return the same as getRawTypeName()
        assertEquals(jv.getRawTypeName(), jv.getJavaTypeName());

        // setJavaType() should behave like setType()
        jv.setJavaType(Integer.class);
        assertEquals(Integer.class, jv.getRawType());

        // getJavaType() should be equivalent to getRawType()
        assertEquals(jv.getRawType(), jv.getJavaType());
    }

    /** --------------------------- Edge‑case and exception tests --------------------------- */

    @Test
    public void testSetTypeWithNullDoesNothing() {
        JsonValue jv = new TestJsonValue();
        jv.setType(null); // should be a no‑op, no exception
        assertNull(jv.getType());
    }

    @Test
    public void testSetTypeWithSameInstanceIsIgnored() {
        JsonValue jv = new TestJsonValue();
        jv.setType(String.class);
        Type before = jv.getType();

        // Setting the same type again must not change state nor throw
        jv.setType(String.class);
        assertSame(before, jv.getType());
    }

    @Test
    public void testSetTypeWithEqualButDifferentInstanceIsIgnored() {
        JsonValue jv = new TestJsonValue();
        jv.setType(String.class);
        Type before = jv.getType();

        // Using a different Type object that equals the previous one
        Type equalType = new java.lang.reflect.Type() {
            @Override
            public String getTypeName() {
                return String.class.getTypeName();
            }

            @Override
            public boolean equals(Object obj) {
                return obj instanceof Class && ((Class<?>) obj).equals(String.class);
            }

            @Override
            public int hashCode() {
                return String.class.hashCode();
            }
        };
        jv.setType(equalType);
        // The internal type should still be the original String.class
        assertSame(before, jv.getType());
    }

    @Test
    public void testSetTypeWithObjectClassWhenExistingNonNullIsIgnored() {
        JsonValue jv = new TestJsonValue();
        jv.setType(Integer.class); // set an initial concrete type
        jv.setType(Object.class); // should be ignored per implementation
        assertEquals(Integer.class, jv.getRawType());
    }

    @Test
    public void testSetTypeWithValidNonObjectClassUpdates() {
        JsonValue jv = new TestJsonValue();
        jv.setType(Double.class);
        assertEquals(Double.class, jv.getRawType());
    }

    @Test(expected = JsonIoException.class)
    public void testSetTypeWithUnresolvedTypeThrowsException() {
        JsonValue jv = new TestJsonValue();

        // Obtain a TypeVariable (unresolved generic type) from a generic class
        Type unresolved = GenericHolder.class.getTypeParameters()[0];
        // This should trigger the unresolved‑type guard and throw JsonIoException
        jv.setType(unresolved);
    }

    /** -----------------------------------------------------------------------
     *  Additional sanity checks for utility methods that rely on TypeUtilities
     *  ----------------------------------------------------------------------- */

    @Test
    public void testGetRawTypeNameWhenTypeIsNullReturnsNull() {
        JsonValue jv = new TestJsonValue();
        assertNull(jv.getRawTypeName());
    }

    @Test
    public void testGetRawTypeWhenTypeIsNullReturnsNull() {
        JsonValue jv = new TestJsonValue();
        assertNull(jv.getRawType());
    }
}
