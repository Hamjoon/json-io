package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Accessor_getFieldOrMethodName_11_SBDTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // A simple class with a public field and a public getter method.
        class Sample {
            public int myField;
            public int getMyField() { return myField; }
        }

        // Obtain the reflective objects.
        Field field = Sample.class.getField("myField");
        Method method = Sample.class.getMethod("getMyField");

        // Create Accessor instances for the field and the method.
        Accessor fieldAccessor = Accessor.create(field);
        Accessor methodAccessor = Accessor.create(method);

        // Verify that getFieldOrMethodName returns the underlying name.
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());
        assertEquals("getMyField", methodAccessor.getFieldOrMethodName());
    }
}
