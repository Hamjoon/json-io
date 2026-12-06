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

    // Simple class used for reflection in the test
    private static class Dummy {
        public String name;
        public void setAge(Integer age) { /* no‑op */ }
    }

    @Test
    public void testGetType() throws Exception {
        // ----- Field based Injector -----
        Field nameField = Dummy.class.getDeclaredField("name");
        // Use the constructor that accepts a Field; the remaining arguments are not needed for this test
        Injector fieldInjector = new Injector(nameField, (Object) null, "", "");
        assertEquals("Injector should return the field's type", String.class, fieldInjector.getType());

        // ----- Method based Injector (setter) -----
        Method setAgeMethod = Dummy.class.getDeclaredMethod("setAge", Integer.class);
        // Obtain a MethodHandle for the method and use the constructor that accepts a MethodHandle
        MethodHandle mh = MethodHandles.lookup().unreflect(setAgeMethod);
        // The first argument (Field) is not used for a method‑based injector, so we pass null
        Injector methodInjector = new Injector(null, mh, "", "");
        assertEquals("Injector should return the method's single parameter type", Integer.class, methodInjector.getType());
    }
}
