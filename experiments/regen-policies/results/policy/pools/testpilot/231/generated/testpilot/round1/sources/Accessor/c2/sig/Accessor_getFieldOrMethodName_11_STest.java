package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_STest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Simple class with a field and a method to be wrapped by Accessor.
        class Sample {
            public int myField;
            public void myMethod() { }
        }

        Field field = Sample.class.getDeclaredField("myField");
        Method method = Sample.class.getDeclaredMethod("myMethod");

        // Accessor does not expose a public constructor; use reflection to create instances.
        Constructor<Accessor> fieldCtor = Accessor.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Accessor fieldAccessor = fieldCtor.newInstance(field);

        Constructor<Accessor> methodCtor = Accessor.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Accessor methodAccessor = methodCtor.newInstance(method);

        // ----- Act & Assert ---------------------------------------------------
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
