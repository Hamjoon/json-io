package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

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
        Injector fieldInjector = new Injector(field);
        // For a field the display name is expected to be the field name itself.
        assertEquals("myField", fieldInjector.getDisplayName());

        // ----- Test with a method ------------------------------------------------
        Method method = Dummy.class.getMethod("setMyField", int.class);
        Injector methodInjector = new Injector(method);
        // For a method the display name is expected to be the method name followed by "()".
        assertEquals("setMyField()", methodInjector.getDisplayName());
    }
}
