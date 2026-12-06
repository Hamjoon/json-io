package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int sampleField;
        public void sampleMethod() { }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a field -----
        Field field = Sample.class.getDeclaredField("sampleField");
        Accessor fieldAccessor = new Accessor(field);
        assertEquals("sampleField", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method -----
        Method method = Sample.class.getDeclaredMethod("sampleMethod");
        Accessor methodAccessor = new Accessor(method);
        assertEquals("sampleMethod", methodAccessor.getFieldOrMethodName());
    }
}
