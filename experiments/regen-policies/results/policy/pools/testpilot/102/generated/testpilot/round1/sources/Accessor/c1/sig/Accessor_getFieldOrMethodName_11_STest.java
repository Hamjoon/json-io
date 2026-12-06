package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int myField;

        public void myMethod() { }

        private String getSecret() { return "secret"; }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // --- Field accessor -------------------------------------------------
        Field field = Sample.class.getDeclaredField("myField");
        Accessor fieldAccessor = new Accessor(field);
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // --- Method accessor (regular method) -------------------------------
        Method method = Sample.class.getDeclaredMethod("myMethod");
        Accessor methodAccessor = new Accessor(method);
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());

        // --- Method accessor (getter‑style method) -------------------------
        Method getter = Sample.class.getDeclaredMethod("getSecret");
        Accessor getterAccessor = new Accessor(getter);
        assertEquals("getSecret", getterAccessor.getFieldOrMethodName());
    }
}
