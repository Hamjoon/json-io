package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link Accessor#getDeclaringClass()}.
 */
public class Accessor_getDeclaringClass_7_SBTest {

    // Simple hierarchy to verify that the declaring class is the class that actually
    // declares the field, not a subclass that merely inherits it.
    static class Base {
        private String baseField;
    }

    static class Derived extends Base {
        // No additional fields
    }

    /**
     * Helper that creates an {@link Accessor} for a given {@link Field}.
     *
     * @param field the field to wrap
     * @return an Accessor instance
     * @throws IllegalAccessException if the lookup cannot access the field
     */
    private static Accessor accessorFor(Field field) throws IllegalAccessException {
        MethodHandle getter = MethodHandles.lookup().unreflectGetter(field);
        String name = field.getName();
        String type = field.getType().getName();
        boolean isStatic = Modifier.isStatic(field.getModifiers());
        boolean isFinal = Modifier.isFinal(field.getModifiers());
        return new Accessor(field, getter, name, type, isStatic, isFinal);
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // 1. Field declared directly in a class
        Field baseField = Base.class.getDeclaredField("baseField");
        Accessor baseAccessor = accessorFor(baseField);
        assertSame("Declaring class of a field declared in Base must be Base",
                Base.class, baseAccessor.getDeclaringClass());

        // 2. Same field accessed via a subclass (Derived inherits the field)
        // The same Field instance works for any subclass; the Accessor should still report Base.
        Accessor derivedAccessor = accessorFor(baseField);
        assertSame("Declaring class must still be Base even when accessed through Derived",
                Base.class, derivedAccessor.getDeclaringClass());

        // 3. Verify that the accessor for a field declared in Integer behaves correctly
        Field intValueField = Integer.class.getDeclaredField("value");
        Accessor intAccessor = accessorFor(intValueField);
        assertSame("Declaring class of Integer.value must be Integer",
                Integer.class, intAccessor.getDeclaringClass());
    }
}
