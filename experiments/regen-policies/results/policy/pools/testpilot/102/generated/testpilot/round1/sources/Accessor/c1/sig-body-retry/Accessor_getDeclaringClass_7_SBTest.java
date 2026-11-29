package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

/**
 * Tests for {@link Accessor#getDeclaringClass()}.
 */
public class Accessor_getDeclaringClass_7_SBTest {

    // Simple class used to obtain a known declaring class for a field.
    private static class Sample {
        public int sampleField;
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // Obtain the Field instance for Sample.sampleField
        Field field = Sample.class.getDeclaredField("sampleField");

        // The current Accessor constructor requires additional parameters.
        // We provide a MethodHandle for the field getter and dummy values for the
        // remaining arguments (name, description, and two boolean flags).  The
        // exact values of the extra arguments are irrelevant for this test,
        // which only cares about the declaring class.
        MethodHandle getterHandle = MethodHandles.lookup().unreflectGetter(field);
        Accessor accessor = new Accessor(field, getterHandle, null, null, false, false);

        // Verify that getDeclaringClass() returns the class that actually declares
        // the field (Sample.class).
        Class<?> declaringClass = accessor.getDeclaringClass();

        // Use both JUnit's assertEquals and Hamcrest's assertThat for illustration.
        assertEquals("Declaring class should be Sample", Sample.class, declaringClass);
        assertThat("Declaring class should be Sample", declaringClass, Matchers.sameInstance(Sample.class));
    }
}
