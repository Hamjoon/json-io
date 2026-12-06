package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Accessor_getFieldOrMethodName_11_SBTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Sample class with a field and a method to be used for the test
        class Sample {
            public int myField;
            public void myMethod() { }
        }

        // Obtain the reflective objects
        Field field = Sample.class.getField("myField");
        Method method = Sample.class.getMethod("myMethod");

        // Create Accessor instances for the field and the method
        Accessor fieldAccessor = new Accessor(field);
        Accessor methodAccessor = new Accessor(method);

        // Verify that getFieldOrMethodName returns the correct names
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
