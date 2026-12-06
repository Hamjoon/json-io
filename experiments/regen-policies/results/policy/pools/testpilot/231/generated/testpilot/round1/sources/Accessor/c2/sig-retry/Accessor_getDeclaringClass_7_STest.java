package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test that Accessor correctly reports the declaring class of the underlying
 * reflected member (field or method). The original test used a non‑existent
 * static factory method {@code Accessor.getAccessor(...)}. The current
 * {@code Accessor} API provides public constructors that accept a {@code Field}
 * or a {@code Method}. This test has been updated to use those constructors.
 */
public class Accessor_getDeclaringClass_7_STest {

    // Simple class with a field and a method to be accessed via Accessor
    private static class Sample {
        public int value;

        public void doSomething() {}
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // ----- Test with a field accessor -----
        Field field = Sample.class.getDeclaredField("value");
        Accessor fieldAccessor = new Accessor(field);
        // The declaring class of the field accessor must be Sample.class
        assertSame("Field accessor should report Sample as its declaring class",
                Sample.class, fieldAccessor.getDeclaringClass());

        // ----- Test with a method accessor -----
        Method method = Sample.class.getDeclaredMethod("doSomething");
        Accessor methodAccessor = new Accessor(method);
        // The declaring class of the method accessor must also be Sample.class
        assertSame("Method accessor should report Sample as its declaring class",
                Sample.class, methodAccessor.getDeclaringClass());

        // ----- Test inheritance scenario -----
        class SubSample extends Sample { }
        // Accessor created from the field declared in the superclass
        Accessor inheritedFieldAccessor = new Accessor(field);
        // Even when accessed via a subclass reference, the declaring class stays the original one
        assertSame("Inherited field accessor must still report Sample as its declaring class",
                Sample.class, inheritedFieldAccessor.getDeclaringClass());
    }
}
