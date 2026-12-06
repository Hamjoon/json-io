package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;

/**
 * Tests for {@link Injector#getDisplayName()}.
 */
public class Injector_getDisplayName_7_STest {

    // Simple class used to obtain reflective members for the test.
    private static class Dummy {
        public int myField;

        public void setMyField(int value) { /* no‑op */ }
    }

    @Test
    public void testGetDisplayName() throws Exception {
        // ----- Test with a field -------------------------------------------------
        Field field = Dummy.class.getField("myField");
        // For a field the Injector expects the field, a null MethodHandle,
        // the logical name and the display name (both are the field name).
        Injector fieldInjector = new Injector(field, null, field.getName(), field.getName());
        // For a field the display name is expected to be the field name itself.
        assertEquals("myField", fieldInjector.getDisplayName());

        // ----- Test with a method ------------------------------------------------
        Method method = Dummy.class.getMethod("setMyField", int.class);
        // Obtain a MethodHandle for the method.
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);
        // For a method the Injector expects a null Field, the MethodHandle,
        // the logical name (method name) and the display name (method name + "()").
        Injector methodInjector = new Injector(null, methodHandle, method.getName(), method.getName() + "()");
        // For a method the display name is expected to be the method name followed by "()".
        assertEquals("setMyField()", methodInjector.getDisplayName());
    }
}
