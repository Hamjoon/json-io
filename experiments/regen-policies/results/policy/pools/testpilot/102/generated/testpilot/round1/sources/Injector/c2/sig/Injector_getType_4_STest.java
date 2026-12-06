package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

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
        Injector fieldInjector = new Injector(nameField);
        assertEquals("Injector should return the field's type", String.class, fieldInjector.getType());

        // ----- Method based Injector (setter) -----
        Method setAgeMethod = Dummy.class.getDeclaredMethod("setAge", Integer.class);
        Injector methodInjector = new Injector(setAgeMethod);
        assertEquals("Injector should return the method's single parameter type", Integer.class, methodInjector.getType());
    }
}
