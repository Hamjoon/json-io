package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#retrieve(Object)} covering the different execution paths:
 * <ul>
 *   <li>MethodHandle succeeds.</li>
 *   <li>MethodHandle fails and falls back to the field.</li>
 *   <li>No MethodHandle (null) – direct field access.</li>
 *   <li>Both MethodHandle and field access fail – returns {@code null}.</li>
 * </ul>
 */
public class Accessor_retrieve_3_SBTest {

    // Simple bean used for the tests
    public static class TestBean {
        public int value = 42;

        public int getValue() {
            return value;
        }

        // Method that deliberately throws an exception – used to force a fallback
        public int getValueAndFail() {
            throw new RuntimeException("forced failure");
        }
    }

    @Test
    public void testRetrieve() throws Exception {
        // --------------------------------------------------------------------
        // 1. MethodHandle works – should return the value via the handle
        // --------------------------------------------------------------------
        Field field = TestBean.class.getDeclaredField("value");
        field.setAccessible(true);
        MethodHandle goodHandle = MethodHandles.lookup()
                .findVirtual(TestBean.class, "getValue", MethodType.methodType(int.class));

        Accessor accessorGood = createAccessor(field, goodHandle);
        TestBean bean = new TestBean();
        Object resultGood = accessorGood.retrieve(bean);
        assertThat("MethodHandle should return the bean's value", resultGood, Matchers.equalTo(42));

        // --------------------------------------------------------------------
        // 2. MethodHandle throws – should fall back to field access
        // --------------------------------------------------------------------
        MethodHandle failingHandle = MethodHandles.lookup()
                .findVirtual(TestBean.class, "getValueAndFail", MethodType.methodType(int.class));

        Accessor accessorFallback = createAccessor(field, failingHandle);
        Object resultFallback = accessorFallback.retrieve(bean);
        assertThat("When MethodHandle fails, retrieve should fall back to the field", resultFallback, Matchers.equalTo(42));

        // --------------------------------------------------------------------
        // 3. No MethodHandle (null) – direct field access
        // --------------------------------------------------------------------
        Accessor accessorNoHandle = createAccessor(field, null);
        Object resultNoHandle = accessorNoHandle.retrieve(bean);
        assertThat("When MethodHandle is null, retrieve should use the field directly", resultNoHandle, Matchers.equalTo(42));

        // --------------------------------------------------------------------
        // 4. Both MethodHandle and field access fail – should return null
        // --------------------------------------------------------------------
        // Make the field inaccessible to force IllegalAccessException
        Field inaccessibleField = TestBean.class.getDeclaredField("value");
        // Do NOT set accessible – the default is false for a public field, but we
        // explicitly clear the accessible flag to guarantee a failure.
        inaccessibleField.setAccessible(false);

        // Use a MethodHandle that throws (same as step 2)
        Accessor accessorBothFail = createAccessor(inaccessibleField, failingHandle);
        Object resultBothFail = accessorBothFail.retrieve(bean);
        assertNull("When both MethodHandle and field access fail, retrieve should return null", resultBothFail);
    }

    /**
     * Helper that creates an {@link Accessor} instance using reflection.
     * The {@code Accessor} class does not expose a public constructor in the
     * source snippet, so we locate a suitable constructor (Field, MethodHandle)
     * or fall back to the no‑arg constructor and set the private fields directly.
     */
    private Accessor createAccessor(Field field, MethodHandle handle) throws Exception {
        // Try to find a (Field, MethodHandle) constructor first
        try {
            java.lang.reflect.Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class, MethodHandle.class);
            ctor.setAccessible(true);
            return ctor.newInstance(field, handle);
        } catch (NoSuchMethodException ignored) {
            // No such constructor – use the default constructor and set fields manually
            java.lang.reflect.Constructor<Accessor> defaultCtor = Accessor.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            Accessor accessor = defaultCtor.newInstance();

            // Set the private 'field' member
            java.lang.reflect.Field fieldMember = Accessor.class.getDeclaredField("field");
            fieldMember.setAccessible(true);
            fieldMember.set(accessor, field);

            // Set the private 'methodHandle' member (may be null)
            java.lang.reflect.Field mhMember = Accessor.class.getDeclaredField("methodHandle");
            mhMember.setAccessible(true);
            mhMember.set(accessor, handle);

            return accessor;
        }
    }
}
