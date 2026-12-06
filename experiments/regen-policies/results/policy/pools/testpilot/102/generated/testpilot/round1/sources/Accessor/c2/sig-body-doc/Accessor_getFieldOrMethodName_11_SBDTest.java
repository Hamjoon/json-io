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

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // A simple class with a field and a method to be used for reflection.
        class Sample {
            public int myField;
            public void myMethod() { }
        }

        // Obtain the reflective objects.
        Field field = Sample.class.getDeclaredField("myField");
        Method method = Sample.class.getDeclaredMethod("myMethod");

        // Create Accessor instances.  The Accessor class in json‑io provides
        // public constructors that accept a Field or a Method.
        Accessor fieldAccessor = new Accessor(field);
        Accessor methodAccessor = new Accessor(method);

        // ----- Act -----------------------------------------------------------
        String fieldName = fieldAccessor.getFieldOrMethodName();
        String methodName = methodAccessor.getFieldOrMethodName();

        // ----- Assert --------------------------------------------------------
        assertEquals("myField", fieldName);
        assertEquals("myMethod", methodName);
    }
}
