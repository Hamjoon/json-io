package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@link Accessor#getFieldOrMethodName()} method.
 */
public class Accessor_getFieldOrMethodName_11_STest {

    /** Simple class used to obtain a field and a method via reflection. */
    static class Dummy {
        public int sampleField;
        public void sampleMethod() {}
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a field accessor -----
        Field field = Dummy.class.getDeclaredField("sampleField");

        // Accessor has a package‑private constructor that accepts an AccessibleObject.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(AccessibleObject.class);
        ctor.setAccessible(true);
        Accessor fieldAccessor = ctor.newInstance(field);

        assertEquals("sampleField", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method accessor -----
        Method method = Dummy.class.getDeclaredMethod("sampleMethod");

        Accessor methodAccessor = ctor.newInstance(method);

        assertEquals("sampleMethod", methodAccessor.getFieldOrMethodName());
    }
}
