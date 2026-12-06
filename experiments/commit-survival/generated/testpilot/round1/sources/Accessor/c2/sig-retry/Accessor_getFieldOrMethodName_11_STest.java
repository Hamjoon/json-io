package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_getFieldOrMethodName_11_STest {

    // Simple class used to obtain a Field and a Method for testing.
    private static class Sample {
        public int myField;

        public int getMyField() {
            return myField;
        }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- test with a Field -----
        Field field = Sample.class.getDeclaredField("myField");

        // Find a constructor that accepts a Field and a boolean (isGetter flag).
        // In the current json‑io implementation the constructor signature is
        // Accessor(Field field, boolean isGetter).  The boolean value is not used
        // by getFieldOrMethodName, so we can pass either true or false.
        Constructor<Accessor> fieldCtor = null;
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 2 && p[0] == Field.class && p[1] == boolean.class) {
                //noinspection unchecked
                fieldCtor = (Constructor<Accessor>) c;
                break;
            }
        }
        assertNotNull("Accessor should have a constructor that takes a Field and a boolean", fieldCtor);
        fieldCtor.setAccessible(true);
        Accessor fieldAccessor = fieldCtor.newInstance(field, false);

        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // ----- test with a Method -----
        Method method = Sample.class.getDeclaredMethod("getMyField");

        // Find a constructor that accepts a Method and a boolean (isGetter flag).
        Constructor<Accessor> methodCtor = null;
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] p = c.getParameterTypes();
            if (p.length == 2 && p[0] == Method.class && p[1] == boolean.class) {
                //noinspection unchecked
                methodCtor = (Constructor<Accessor>) c;
                break;
            }
        }
        assertNotNull("Accessor should have a constructor that takes a Method and a boolean", methodCtor);
        methodCtor.setAccessible(true);
        // Pass true to indicate this is a getter method (the flag value is not used by getFieldOrMethodName).
        Accessor methodAccessor = methodCtor.newInstance(method, true);

        assertEquals("getMyField", methodAccessor.getFieldOrMethodName());
    }
}
