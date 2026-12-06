package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 *
 * The {@code Accessor} class does not expose a public constructor that takes a {@code Field}
 * or {@code Method}.  Its constructors are package‑private and their signatures have changed
 * across library versions (e.g. they may accept additional boolean flags).  This test therefore
 * discovers a suitable constructor via reflection, supplies default values for any extra
 * parameters, and verifies that {@code getFieldOrMethodName()} returns the expected name.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Sample class with a field and a method
        class Sample {
            private int value;

            public int getValue() {
                return value;
            }
        }

        // Obtain the reflective objects
        Field field = Sample.class.getDeclaredField("value");
        Method method = Sample.class.getDeclaredMethod("getValue");

        // Create Accessor instances using the (possibly) version‑dependent constructors
        Accessor fieldAccessor = createAccessorForField(field);
        Accessor methodAccessor = createAccessorForMethod(method);

        // Verify that the accessor reports the correct underlying name.
        assertEquals("value", fieldAccessor.getFieldOrMethodName());
        assertEquals("getValue", methodAccessor.getFieldOrMethodName());
    }

    /** Finds a package‑private constructor that accepts a {@link Field} as its first argument,
     *  supplies default values for any additional parameters, and creates an {@link Accessor}
     *  instance. */
    private Accessor createAccessorForField(Field field) throws Exception {
        for (Constructor<?> ctor : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length > 0 && params[0] == Field.class) {
                Object[] args = new Object[params.length];
                args[0] = field;
                for (int i = 1; i < params.length; i++) {
                    args[i] = defaultValue(params[i]);
                }
                ctor.setAccessible(true);
                return (Accessor) ctor.newInstance(args);
            }
        }
        throw new IllegalStateException("No suitable Accessor constructor for Field");
    }

    /** Finds a package‑private constructor that accepts a {@link Method} as its first argument,
     *  supplies default values for any additional parameters, and creates an {@link Accessor}
     *  instance. */
    private Accessor createAccessorForMethod(Method method) throws Exception {
        for (Constructor<?> ctor : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length > 0 && params[0] == Method.class) {
                Object[] args = new Object[params.length];
                args[0] = method;
                for (int i = 1; i < params.length; i++) {
                    args[i] = defaultValue(params[i]);
                }
                ctor.setAccessible(true);
                return (Accessor) ctor.newInstance(args);
            }
        }
        throw new IllegalStateException("No suitable Accessor constructor for Method");
    }

    /** Returns a sensible default value for the given type (used for filler arguments). */
    private Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) return false;
        if (type == byte.class)    return (byte) 0;
        if (type == short.class)   return (short) 0;
        if (type == int.class)     return 0;
        if (type == long.class)    return 0L;
        if (type == char.class)    return '\0';
        if (type == float.class)   return 0f;
        if (type == double.class)  return 0d;
        throw new IllegalArgumentException("Unsupported primitive type: " + type);
    }
}
