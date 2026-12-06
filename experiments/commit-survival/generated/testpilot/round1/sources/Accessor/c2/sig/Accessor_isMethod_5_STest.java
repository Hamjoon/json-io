package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int field;
        public void method() {}
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Method and a Field from the Sample class
        Method m = Sample.class.getMethod("method");
        Field f = Sample.class.getField("field");

        // Create Accessor instances for each member.
        // The Accessor class provides a static factory method `create` that
        // accepts either a Method or a Field and returns an appropriate Accessor.
        Accessor methodAccessor = Accessor.create(m);
        Accessor fieldAccessor  = Accessor.create(f);

        // Verify that the Accessor created from a Method reports true,
        // while the one created from a Field reports false.
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());

        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
    }
}
