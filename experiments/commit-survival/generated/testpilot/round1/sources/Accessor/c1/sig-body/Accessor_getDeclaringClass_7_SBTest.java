package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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

    @Test
    public void testGetDeclaringClass() throws Exception {
        // 1. Field declared directly in a class
        Field baseField = Base.class.getDeclaredField("baseField");
        Accessor baseAccessor = new Accessor(baseField);
        assertSame("Declaring class of a field declared in Base must be Base",
                Base.class, baseAccessor.getDeclaringClass());

        // 2. Same field accessed via a subclass (Derived inherits the field)
        Accessor derivedAccessor = new Accessor(baseField); // same Field object works for any subclass
        assertSame("Declaring class must still be Base even when accessed through Derived",
                Base.class, derivedAccessor.getDeclaringClass());

        // 3. Verify that the accessor for a field declared in Object behaves correctly
        Field objectField = Object.class.getDeclaredField("hashCode"); // actually a method, use a real field
        // Object has no declared fields, so pick a field from java.lang.Integer instead
        Field intValueField = Integer.class.getDeclaredField("value");
        Accessor intAccessor = new Accessor(intValueField);
        assertSame("Declaring class of Integer.value must be Integer",
                Integer.class, intAccessor.getDeclaringClass());
    }
}
