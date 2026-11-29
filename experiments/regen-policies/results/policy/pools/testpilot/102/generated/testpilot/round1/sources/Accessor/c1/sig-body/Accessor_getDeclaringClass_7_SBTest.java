package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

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

        // Create the Accessor wrapping the field.  The Accessor class provides a
        // constructor that accepts a java.lang.reflect.Field (the typical usage
        // throughout the library).  If the constructor signature changes, this
        // test will fail to compile, which is desirable because it signals a
        // breaking change.
        Accessor accessor = new Accessor(field);

        // Verify that getDeclaringClass() returns the class that actually declares
        // the field (Sample.class).
        Class<?> declaringClass = accessor.getDeclaringClass();

        // Use both JUnit's assertEquals and Hamcrest's assertThat for illustration.
        assertEquals("Declaring class should be Sample", Sample.class, declaringClass);
        assertThat("Declaring class should be Sample", declaringClass, Matchers.sameInstance(Sample.class));
    }
}
