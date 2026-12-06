package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_create_1_SBTest {

    // Simple test bean with fields of different visibility
    public static class TestBean {
        public int publicInt;
        private String privateString;
        static long staticLong;
    }

    /**
     * Helper that finds the first {@link MethodHandle} field declared in {@link Injector}.
     * The actual field name may differ between library versions, so we locate it by type.
     */
    private static Field findMethodHandleField() {
        for (Field f : Injector.class.getDeclaredFields()) {
            if (MethodHandle.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        fail("Injector does not contain a MethodHandle field");
        return null; // unreachable
    }

    @Test
    public void testCreate() throws Exception {
        // ----- 1. public, non‑static field -------------------------------------------------
        Field publicField = TestBean.class.getField("publicInt");
        Injector publicInjector = Injector.create(publicField, "uniquePublic");
        assertNotNull("Injector should be created for a public field", publicInjector);

        // Verify that the unique field name is stored correctly (via reflection on Injector)
        Field uniqNameField = Injector.class.getDeclaredField("uniqueFieldName");
        uniqNameField.setAccessible(true);
        String uniqNameValue = (String) uniqNameField.get(publicInjector);
        assertEquals("uniquePublic", uniqNameValue);

        // Verify that the underlying MethodHandle is not null
        Field handleField = findMethodHandleField();
        MethodHandle mh = (MethodHandle) handleField.get(publicInjector);
        assertNotNull("MethodHandle should be present for public field", mh);

        // ----- 2. private, non‑static field -----------------------------------------------
        Field privateField = TestBean.class.getDeclaredField("privateString");
        Injector privateInjector = Injector.create(privateField, "uniquePrivate");
        assertNotNull("Injector should be created for a private field after setAccessible", privateInjector);

        String uniqNameValue2 = (String) uniqNameField.get(privateInjector);
        assertEquals("uniquePrivate", uniqNameValue2);
        MethodHandle mh2 = (MethodHandle) handleField.get(privateInjector);
        assertNotNull("MethodHandle should be present for private field", mh2);

        // ----- 3. static field (should also succeed, but setAccessible is not required) ----
        Field staticField = TestBean.class.getDeclaredField("staticLong");
        Injector staticInjector = Injector.create(staticField, "uniqueStatic");
        assertNotNull("Injector should be created for a static field", staticInjector);

        String uniqNameValue3 = (String) uniqNameField.get(staticInjector);
        assertEquals("uniqueStatic", uniqNameValue3);
        MethodHandle mh3 = (MethodHandle) handleField.get(staticInjector);
        assertNotNull("MethodHandle should be present for static field", mh3);
    }
}
