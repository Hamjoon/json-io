package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Sample class with a field and a method
        class Sample {
            private int value;

            public int getValue() {
                return value;
            }
        }

        // Obtain the reflective objects
        Field field = Sample.class.getDeclaredField("value");
        Method method = Sample.class.getDeclaredMethod("getValue");

        // Create Accessor instances via the (likely) package‑private constructors.
        // If the constructors are not public we make them accessible.
        Constructor<Accessor> fieldCtor = Accessor.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Accessor fieldAccessor = fieldCtor.newInstance(field);

        Constructor<Accessor> methodCtor = Accessor.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Accessor methodAccessor = methodCtor.newInstance(method);

        // Verify that the accessor reports the correct underlying name.
        assertEquals("value", fieldAccessor.getFieldOrMethodName());
        assertEquals("getValue", methodAccessor.getFieldOrMethodName());
    }
}
