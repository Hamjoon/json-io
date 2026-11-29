package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#retrieve(Object)} covering the three possible execution paths:
 * <ul>
 *   <li>field access when no MethodHandle is present</li>
 *   <li>MethodHandle invocation when present</li>
 *   <li>exception handling – any Throwable should cause {@code null} to be returned</li>
 * </ul>
 */
public class Accessor_retrieve_3_SBTest {

    // Simple bean used for the tests
    private static class TestBean {
        public int value = 123;

        public int getValue() {
            return 456;
        }

        public int explode() {
            throw new RuntimeException("boom");
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // -----------------------------------------------------------------
        // 1) Field access (methodHandle == null) – should return the field value
        // -----------------------------------------------------------------
        Field valueField = TestBean.class.getDeclaredField("value");
        valueField.setAccessible(true);
        // Accessor constructor (Field, MethodHandle, String, String, boolean, boolean)
        // The extra parameters are not needed for this test, so we pass null / false.
        Accessor fieldAccessor = new Accessor(valueField, null, null, null, false, false);

        TestBean bean = new TestBean();
        bean.value = 777;                     // change the field to a known value
        Object fieldResult = fieldAccessor.retrieve(bean);
        assertEquals("Field accessor should return the field value", 777, fieldResult);

        // -----------------------------------------------------------------
        // 2) MethodHandle invocation – should return the method result, not the field
        // -----------------------------------------------------------------
        Method getValueMethod = TestBean.class.getDeclaredMethod("getValue");
        getValueMethod.setAccessible(true);
        MethodHandle getValueHandle = MethodHandles.lookup().unreflect(getValueMethod);
        // The field argument is irrelevant when a MethodHandle is present; we can reuse the same field
        Accessor methodAccessor = new Accessor(valueField, getValueHandle, null, null, false, false);

        Object methodResult = methodAccessor.retrieve(bean);
        assertEquals("MethodHandle accessor should return the method result", 456, methodResult);

        // -----------------------------------------------------------------
        // 3) Throwable handling – any exception from the MethodHandle should yield null
        // -----------------------------------------------------------------
        Method explodeMethod = TestBean.class.getDeclaredMethod("explode");
        explodeMethod.setAccessible(true);
        MethodHandle explodeHandle = MethodHandles.lookup().unreflect(explodeMethod);
        Accessor explodeAccessor = new Accessor(null, explodeHandle, null, null, false, false);

        Object explodeResult = explodeAccessor.retrieve(bean);
        assertNull("When the MethodHandle throws, retrieve should return null", explodeResult);
    }
}
