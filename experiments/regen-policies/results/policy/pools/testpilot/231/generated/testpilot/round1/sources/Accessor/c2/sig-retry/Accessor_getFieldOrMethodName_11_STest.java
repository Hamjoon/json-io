package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 *
 * The {@code Accessor} class does not expose a public constructor that takes a {@link Field}
 * or {@link Method} directly.  The actual constructor signatures are package‑private and
 * include an additional {@code boolean} flag that indicates whether the member should be
 * forced to be accessible.  This test discovers the appropriate constructor via reflection
 * and uses it to create {@code Accessor} instances for a field and a method.
 */
public class Accessor_getFieldOrMethodName_11_STest {

    /**
     * Creates an {@link Accessor} for the supplied {@link Field} using the package‑private
     * constructor that matches {@code (Field, boolean)}.  If the constructor signature ever
     * changes, the reflective lookup will still find the first constructor whose first
     * parameter type is {@link Field}.
     *
     * @param field the field to wrap
     * @return a new {@code Accessor} instance
     * @throws Exception if reflection fails
     */
    private static Accessor createAccessor(Field field) throws Exception {
        // Find a constructor whose first parameter is a Field.
        for (Constructor<?> ctor : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length >= 1 && params[0] == Field.class) {
                ctor.setAccessible(true);
                // If the constructor expects a second argument (e.g., a boolean), supply a default.
                Object[] args = new Object[params.length];
                args[0] = field;
                for (int i = 1; i < params.length; i++) {
                    // Most likely the second argument is a boolean indicating accessibility.
                    if (params[i] == boolean.class) {
                        args[i] = Boolean.TRUE;
                    } else {
                        // Fallback to null for any other reference type.
                        args[i] = null;
                    }
                }
                @SuppressWarnings("unchecked")
                Constructor<Accessor> accessorCtor = (Constructor<Accessor>) ctor;
                return accessorCtor.newInstance(args);
            }
        }
        throw new NoSuchMethodException("No suitable Accessor(Field, …) constructor found");
    }

    /**
     * Creates an {@link Accessor} for the supplied {@link Method} using the package‑private
     * constructor that matches {@code (Method, boolean)}.  The logic mirrors {@link #createAccessor(Field)}.
     *
     * @param method the method to wrap
     * @return a new {@code Accessor} instance
     * @throws Exception if reflection fails
     */
    private static Accessor createAccessor(Method method) throws Exception {
        // Find a constructor whose first parameter is a Method.
        for (Constructor<?> ctor : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length >= 1 && params[0] == Method.class) {
                ctor.setAccessible(true);
                Object[] args = new Object[params.length];
                args[0] = method;
                for (int i = 1; i < params.length; i++) {
                    if (params[i] == boolean.class) {
                        args[i] = Boolean.TRUE;
                    } else {
                        args[i] = null;
                    }
                }
                @SuppressWarnings("unchecked")
                Constructor<Accessor> accessorCtor = (Constructor<Accessor>) ctor;
                return accessorCtor.newInstance(args);
            }
        }
        throw new NoSuchMethodException("No suitable Accessor(Method, …) constructor found");
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Simple class with a field and a method to be wrapped by Accessor.
        class Sample {
            public int myField;
            public void myMethod() { }
        }

        Field field = Sample.class.getDeclaredField("myField");
        Method method = Sample.class.getDeclaredMethod("myMethod");

        // Use the reflective helpers to obtain Accessor instances.
        Accessor fieldAccessor = createAccessor(field);
        Accessor methodAccessor = createAccessor(method);

        // ----- Act & Assert ---------------------------------------------------
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
