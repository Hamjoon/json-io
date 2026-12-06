package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getUniqueFieldName()} method.
 * The test creates a parent class and a child class that both declare a field
 * with the same name. According to the contract, the field declared in the
 * parent class must be qualified with the short name of its declaring class,
 * while the field declared in the child class keeps the simple name.
 */
public class Accessor_getUniqueFieldName_10_SBDTest {

    // Simple class hierarchy with duplicate field names
    static class Parent {
        public int duplicate;
    }

    static class Child extends Parent {
        public int duplicate;
    }

    /**
     * Helper that creates an {@link Accessor} instance for the supplied {@link Field}.
     * The concrete {@code Accessor} constructor is not part of the public API, and its
     * signature may change between library versions.  This helper discovers the first
     * constructor that accepts a {@code Field} as its first argument and supplies sensible
     * default values for the remaining parameters (null for {@code Method}s, {@code false}
     * for {@code boolean}s, etc.).
     */
    private static Accessor createAccessor(Field field) throws Exception {
        // Find a constructor whose first parameter is a Field
        for (Constructor<?> ctor : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length > 0 && params[0] == Field.class) {
                // Build an argument array matching the constructor's parameter count
                Object[] args = new Object[params.length];
                args[0] = field;                     // the field we want to wrap
                for (int i = 1; i < params.length; i++) {
                    Class<?> p = params[i];
                    if (p == Method.class) {
                        args[i] = null;               // no getter/setter needed for this test
                    } else if (p == boolean.class || p == Boolean.class) {
                        args[i] = false;              // default boolean value
                    } else if (p.isPrimitive()) {
                        // Primitive types other than boolean – use zero-equivalent
                        args[i] = 0;
                    } else {
                        args[i] = null;               // fallback for any reference type
                    }
                }
                ctor.setAccessible(true);
                return (Accessor) ctor.newInstance(args);
            }
        }
        throw new IllegalStateException("No suitable Accessor constructor found");
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the two Field objects (one from each class)
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // Create Accessor instances for both fields (no getter/setter needed for this test)
        Accessor parentAccessor = createAccessor(parentField);
        Accessor childAccessor  = createAccessor(childField);

        // Verify the unique field names
        // Child's field should keep the simple name
        assertEquals("duplicate", childAccessor.getUniqueFieldName());

        // Parent's field should be qualified with the short name of its declaring class
        assertEquals("Parent.duplicate", parentAccessor.getUniqueFieldName());
    }
}
