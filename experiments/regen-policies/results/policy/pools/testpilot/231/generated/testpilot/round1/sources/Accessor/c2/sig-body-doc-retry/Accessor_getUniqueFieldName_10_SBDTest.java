package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Accessor#getUniqueFieldName()} method.
 * The test creates a parent class and a child class that both declare a field with the same name.
 * According to the contract, the field declared in the parent class should be qualified with the
 * short name of its declaring class, while the field declared in the child class should retain the
 * simple name.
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
     * Helper that creates an instance of {@link Accessor} using the first constructor that
     * accepts a {@link Field} as its first argument.  Any additional parameters are filled
     * with sensible default values (0 for numeric primitives, false for boolean, '\0' for char,
     * and {@code null} for reference types).  This mirrors the way the library creates
     * {@code Accessor} objects internally and avoids the {@code NullPointerException}
     * that occurs when a primitive argument is left {@code null}.
     */
    private Accessor createAccessor(Field field) throws Exception {
        Constructor<?> ctor = null;
        // locate a constructor whose first parameter is exactly java.lang.reflect.Field
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length > 0 && params[0] == Field.class) {
                ctor = c;
                break;
            }
        }
        assertNotNull("Unable to locate a suitable Accessor constructor", ctor);
        ctor.setAccessible(true);

        // Build argument list, supplying defaults for primitive types
        Object[] args = new Object[ctor.getParameterCount()];
        Class<?>[] paramTypes = ctor.getParameterTypes();
        for (int i = 0; i < paramTypes.length; i++) {
            if (i == 0) {
                args[i] = field;               // the Field itself
                continue;
            }
            Class<?> p = paramTypes[i];
            if (!p.isPrimitive()) {
                args[i] = null;
            } else if (p == int.class) {
                args[i] = 0;
            } else if (p == long.class) {
                args[i] = 0L;
            } else if (p == short.class) {
                args[i] = (short) 0;
            } else if (p == byte.class) {
                args[i] = (byte) 0;
            } else if (p == float.class) {
                args[i] = 0f;
            } else if (p == double.class) {
                args[i] = 0d;
            } else if (p == char.class) {
                args[i] = '\0';
            } else if (p == boolean.class) {
                args[i] = false;
            } else {
                // Should never happen, but keep the code safe
                args[i] = null;
            }
        }

        return (Accessor) ctor.newInstance(args);
    }

    @Test
    public void testGetUniqueFieldName() throws Exception {
        // Obtain the Field objects for both the parent and child declarations
        Field parentField = Parent.class.getDeclaredField("duplicate");
        Field childField  = Child.class.getDeclaredField("duplicate");

        // Create Accessor instances using the helper that supplies proper defaults
        Accessor parentAccessor = createAccessor(parentField);
        Accessor childAccessor  = createAccessor(childField);

        // Verify the unique field names
        String parentUnique = parentAccessor.getUniqueFieldName();
        String childUnique  = childAccessor.getUniqueFieldName();

        // The child field should keep the simple name
        assertThat("Child field unique name should be the simple field name",
                childUnique, Matchers.is("duplicate"));

        // The parent field should be qualified with the short declaring class name
        assertThat("Parent field unique name should be qualified with declaring class short name",
                parentUnique, Matchers.is("Parent.duplicate"));
    }
}
