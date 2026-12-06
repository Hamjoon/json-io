package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UnsafeTest {

    /** -----------------------------------------------------------------
     *  Helper classes used in the tests.
     *  ----------------------------------------------------------------- */
    /** Simple POJO whose constructor throws – we use this to prove that
     *  Unsafe.allocateInstance does *not* invoke the constructor. */
    public static class ThrowingCtor {
        static boolean ctorCalled = false;

        public ThrowingCtor() {
            ctorCalled = true;
            throw new RuntimeException("Constructor should not be called");
        }
    }

    /** Abstract class – Unsafe.allocateInstance must fail for it. */
    public abstract static class AbstractSample { }

    /** Primitive wrapper – also cannot be instantiated with Unsafe. */
    public static class PrimitiveWrapper { }

    /** -----------------------------------------------------------------
     *  1. Extracted public methods (signatures) from Unsafe
     *  -----------------------------------------------------------------
     *  public Unsafe() throws InvocationTargetException
     *  public Object allocateInstance(Class<?> clazz)
     *  ----------------------------------------------------------------- */

    /** -----------------------------------------------------------------
     *  Basic test: successful construction of the Unsafe wrapper.
     *  ----------------------------------------------------------------- */
    @Test
    public void testUnsafeConstructionSuccess() throws Exception {
        // The constructor may throw InvocationTargetException if reflection fails.
        // In a normal JDK that provides sun.misc.Unsafe the construction should succeed.
        Unsafe unsafe = new Unsafe();
        assertNotNull("Unsafe instance should not be null", unsafe);
    }

    /** -----------------------------------------------------------------
     *  Basic test: allocateInstance creates an object without invoking its
     *  constructor. We verify this by checking the static flag in the
     *  helper class.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAllocateInstanceCreatesObjectWithoutCallingConstructor() throws Exception {
        // Reset flag before the test
        ThrowingCtor.ctorCalled = false;

        Unsafe unsafe = new Unsafe();
        Object obj = unsafe.allocateInstance(ThrowingCtor.class);

        assertNotNull("allocateInstance should return a non‑null object", obj);
        assertTrue("Returned object should be instance of ThrowingCtor",
                obj instanceof ThrowingCtor);
        assertFalse("Constructor must NOT have been called", ThrowingCtor.ctorCalled);
    }

    /** -----------------------------------------------------------------
     *  Edge case: passing null as the class argument.
     *  Expected: JsonIoException with a message that contains the word “null”.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAllocateInstanceNullClassThrowsJsonIoException() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(null);
            fail("Expected JsonIoException when clazz is null");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("null"));
        }
    }

    /** -----------------------------------------------------------------
     *  Edge case: allocating an abstract class.
     *  Unsafe.allocateInstance should ultimately end up with an
     *  InstantiationException wrapped as JsonIoException.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAllocateInstanceAbstractClassThrowsJsonIoException() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(AbstractSample.class);
            fail("Expected JsonIoException for abstract class");
        } catch (JsonIoException e) {
            // The underlying cause is java.lang.InstantiationException
            assertThat(e.getCause(), instanceOf(InstantiationException.class));
            assertThat(e.getMessage(), containsString(AbstractSample.class.getName()));
        }
    }

    /** -----------------------------------------------------------------
     *  Edge case: allocating a primitive type (int.class). This also results
     *  in an InstantiationException wrapped as JsonIoException.
     *  ----------------------------------------------------------------- */
    @Test
    public void testAllocateInstancePrimitiveClassThrowsJsonIoException() throws Exception {
        Unsafe unsafe = new Unsafe();

        try {
            unsafe.allocateInstance(int.class);
            fail("Expected JsonIoException for primitive class");
        } catch (JsonIoException e) {
            assertThat(e.getCause(), instanceOf(InstantiationException.class));
            assertThat(e.getMessage(), containsString("int"));
        }
    }

    /** -----------------------------------------------------------------
     *  Additional sanity check: allocateInstance on a normal POJO with a
     *  no‑arg constructor that sets a field. The field should retain its
     *  default value (0 / null) because the constructor is bypassed.
     *  ----------------------------------------------------------------- */
    public static class SimplePojo {
        public int value = 42;
        public SimplePojo() {
            value = 99; // would be set only if constructor runs
        }
    }

    @Test
    public void testAllocateInstanceSimplePojoSkipsConstructorLogic() throws Exception {
        Unsafe unsafe = new Unsafe();
        SimplePojo pojo = (SimplePojo) unsafe.allocateInstance(SimplePojo.class);
        assertNotNull(pojo);
        // The field should still have its default initialiser (42), not 99.
        assertEquals("Constructor should not have been executed; field must retain default value",
                42, pojo.value);
    }
}
