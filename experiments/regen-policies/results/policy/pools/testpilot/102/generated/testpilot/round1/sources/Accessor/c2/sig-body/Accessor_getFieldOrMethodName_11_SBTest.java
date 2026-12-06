package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getFieldOrMethodName()} method.
 */
public class Accessor_getFieldOrMethodName_11_SBTest {

    // Simple class used to obtain a Field and a Method via reflection.
    private static class Dummy {
        public int myField;
        public void myMethod() {}
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Obtain reflective objects.
        Field field = Dummy.class.getDeclaredField("myField");
        Method method = Dummy.class.getDeclaredMethod("myMethod");

        // Try to locate a constructor that accepts a Field or a Method (or the common super‑type AccessibleObject).
        Constructor<Accessor> ctor = null;
        try {
            ctor = Accessor.class.getDeclaredConstructor(Field.class);
        } catch (NoSuchMethodException ignored) { }
        if (ctor == null) {
            try {
                ctor = Accessor.class.getDeclaredConstructor(Method.class);
            } catch (NoSuchMethodException ignored) { }
        }
        if (ctor == null) {
            // Fallback to the AccessibleObject constructor that exists in recent versions.
            ctor = Accessor.class.getDeclaredConstructor(java.lang.reflect.AccessibleObject.class);
        }
        ctor.setAccessible(true);

        // Create Accessor for the field and verify the name.
        Accessor fieldAccessor = ctor.newInstance(field);
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());

        // Create Accessor for the method and verify the name.
        Accessor methodAccessor = ctor.newInstance(method);
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
