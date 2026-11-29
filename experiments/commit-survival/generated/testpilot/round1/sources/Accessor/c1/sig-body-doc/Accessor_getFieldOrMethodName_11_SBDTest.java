package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SBDTest {

    // Simple class used to obtain a field and a method for the test.
    private static class Sample {
        public int myField;
        public void myMethod() { /* no‑op */ }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a field -----
        Field field = Sample.class.getDeclaredField("myField");
        // Accessor has a public constructor that accepts a Field (as in json‑io)
        Accessor fieldAccessor = new Accessor(field);
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method -----
        Method method = Sample.class.getDeclaredMethod("myMethod");
        Accessor methodAccessor = new Accessor(method);
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
