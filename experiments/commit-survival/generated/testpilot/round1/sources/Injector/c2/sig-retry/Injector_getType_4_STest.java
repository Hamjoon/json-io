package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Injector#getType()}.
 */
public class Injector_getType_4_STest {

    @Test
    public void testGetType() throws Exception {
        // ----- Field injection -------------------------------------------------
        class FieldTarget {
            public int intField;
        }
        Field field = FieldTarget.class.getDeclaredField("intField");
        // Injector constructor: Injector(Field field, MethodHandle methodHandle, String name, String type)
        Injector fieldInjector = new Injector(field, null, null, null);
        assertEquals("Injector should return the field's type", int.class, fieldInjector.getType());

        // ----- Method injection ------------------------------------------------
        class MethodTarget {
            public void setString(String s) { /* no‑op */ }
        }
        Method method = MethodTarget.class.getDeclaredMethod("setString", String.class);
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);
        Injector methodInjector = new Injector(null, methodHandle, null, null);
        assertEquals("Injector should return the method's single parameter type", String.class, methodInjector.getType());
    }
}
