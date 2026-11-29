package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_STest {

    @Test
    public void testIsMethod() throws Exception {
        // Sample class with a field and a getter method
        class Sample {
            private int value;

            public int getValue() {
                return value;
            }
        }

        // Obtain reflective objects
        Method getter = Sample.class.getDeclaredMethod("getValue");
        Field field = Sample.class.getDeclaredField("value");

        // Create Accessor instances using the factory methods provided by Accessor
        Accessor methodAccessor = Accessor.create(getter);
        Accessor fieldAccessor = Accessor.create(field);

        // Verify that isMethod() correctly distinguishes the two cases
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());
        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
    }
}
