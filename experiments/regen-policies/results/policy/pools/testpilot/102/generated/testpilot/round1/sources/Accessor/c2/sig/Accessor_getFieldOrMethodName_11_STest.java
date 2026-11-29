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

        // Accessor may have a non‑public constructor; obtain it reflectively.
        Constructor<Accessor> fieldCtor = Accessor.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Accessor fieldAccessor = fieldCtor.newInstance(field);

        assertEquals("sampleField", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method accessor -----
        Method method = Dummy.class.getDeclaredMethod("sampleMethod");

        Constructor<Accessor> methodCtor = Accessor.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Accessor methodAccessor = methodCtor.newInstance(method);

        assertEquals("sampleMethod", methodAccessor.getFieldOrMethodName());
    }
}
