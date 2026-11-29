package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 *
 * The {@code Accessor} class does not expose a public constructor that takes a {@link MethodHandle}
 * and a {@link String}.  Its constructor is package‑private and its signature has changed across
 * versions (e.g. it may include a {@code boolean isMethod} flag).  This test discovers the
 * appropriate constructor at runtime and uses it, making the test robust against those
 * implementation details.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    /** Simple class used to obtain a field and a method for the test. */
    private static class Sample {
        private int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Finds a suitable {@code Accessor} constructor.
     *
     * @return a {@link Constructor} that can be used to instantiate an {@code Accessor}
     * @throws NoSuchMethodException if no compatible constructor is found
     */
    private static Constructor<Accessor> findAccessorConstructor() throws NoSuchMethodException {
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();

            // Accept (MethodHandle, String) or (MethodHandle, String, boolean)
            if (p.length == 2 &&
                p[0] == MethodHandle.class &&
                p[1] == String.class) {
                @SuppressWarnings("unchecked")
                Constructor<Accessor> ctor = (Constructor<Accessor>) c;
                return ctor;
            }

            if (p.length == 3 &&
                p[0] == MethodHandle.class &&
                p[1] == String.class &&
                p[2] == boolean.class) {
                @SuppressWarnings("unchecked")
                Constructor<Accessor> ctor = (Constructor<Accessor>) c;
                return ctor;
            }
        }
        throw new NoSuchMethodException("No compatible Accessor constructor found");
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Obtain a MethodHandles.Lookup instance.
        MethodHandles.Lookup lookup = MethodHandles.lookup();

        // ---------- Test with a field ----------
        Field field = Sample.class.getDeclaredField("value");
        MethodHandle fieldGetterHandle = lookup.unreflectGetter(field);

        // Create an Accessor for the field.
        Constructor<Accessor> ctor = findAccessorConstructor();
        ctor.setAccessible(true);
        Accessor fieldAccessor;
        if (ctor.getParameterCount() == 2) {
            fieldAccessor = ctor.newInstance(fieldGetterHandle, field.getName());
        } else { // three‑arg constructor, third argument indicates “isMethod”
            fieldAccessor = ctor.newInstance(fieldGetterHandle, field.getName(), false);
        }

        // Verify that the accessor reports the field name.
        assertEquals("value", fieldAccessor.getFieldOrMethodName());

        // ---------- Test with a method ----------
        Method method = Sample.class.getDeclaredMethod("getValue");
        MethodHandle methodHandle = lookup.unreflect(method);
        Accessor methodAccessor;
        if (ctor.getParameterCount() == 2) {
            methodAccessor = ctor.newInstance(methodHandle, method.getName());
        } else {
            methodAccessor = ctor.newInstance(methodHandle, method.getName(), true);
        }

        // Verify that the accessor reports the method name.
        assertEquals("getValue", methodAccessor.getFieldOrMethodName());
    }
}
