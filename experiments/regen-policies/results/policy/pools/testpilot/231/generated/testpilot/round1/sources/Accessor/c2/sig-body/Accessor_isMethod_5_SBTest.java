package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_SBTest {

    // Simple class used to obtain a Method and a Field via reflection.
    private static class Dummy {
        public void dummyMethod() { /* no‑op */ }
        public int dummyField;
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Method instance and create an Accessor that wraps it.
        Method method = Dummy.class.getMethod("dummyMethod");
        Accessor methodAccessor = new Accessor(method);

        // Obtain a Field instance and create an Accessor that wraps it.
        Field field = Dummy.class.getField("dummyField");
        Accessor fieldAccessor = new Accessor(field);

        // Verify that the accessor created from a Method reports true,
        // while the accessor created from a Field reports false.
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());
        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
    }
}
