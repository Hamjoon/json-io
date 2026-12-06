package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getFieldOrMethodName()} method.
 */
public class Accessor_getFieldOrMethodName_11_SBTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Sample class with a field and a method to be reflected upon
        class Sample {
            public int myField;
            public void myMethod() {}
        }

        // Create an Accessor for the field and verify the name
        Field field = Sample.class.getDeclaredField("myField");
        Accessor fieldAccessor = new Accessor(field);
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // Create an Accessor for the method and verify the name
        Method method = Sample.class.getDeclaredMethod("myMethod");
        Accessor methodAccessor = new Accessor(method);
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
