package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class InjectorTest {

    /* --------------------------------------------------------------
     * Helper classes used for the tests
     * -------------------------------------------------------------- */
    public static class Simple {
        public int value;
    }

    public static class FinalField {
        public final int value = 0;
    }

    public static class WithSetter {
        private int value;

        public void setValue(int v) {
            this.value = v;
        }

        public int getValue() {
            return value;
        }
    }

    /* --------------------------------------------------------------
     * 1. Normal MethodHandle based injection (non‑final field)
     * -------------------------------------------------------------- */
    @Test
    public void testCreateMethodHandleInjection_andInject() throws Exception {
        Field field = Simple.class.getField("value");
        Injector injector = Injector.create(field, "uniqueSimple");
        assertNotNull("Injector should be created for a public non‑final field", injector);

        // verify internal flags (should use MethodHandle, not Field.set())
        boolean useFieldSet = (boolean) getPrivateField(injector, "useFieldSet");
        assertFalse("Injector should not be using Field.set()", useFieldSet);

        Simple obj = new Simple();
        injector.inject(obj, 42);
        assertEquals("Field should be set via MethodHandle", 42, obj.value);
    }

    /* --------------------------------------------------------------
     * 2. Final field fallback (Field.set()) on JDK 8‑16,
     *    or VarHandle based injection on JDK 17+.
     * -------------------------------------------------------------- */
    @Test
    public void testCreateFinalFieldInjection_andInject() throws Exception {
        Field field = FinalField.class.getField("value");
        Injector injector = Injector.create(field, "uniqueFinal");
        assertNotNull("Injector should be created for a final field", injector);

        // Determine which strategy is being used
        Object varHandle = getPrivateField(injector, "varHandle");
        boolean useFieldSet = (boolean) getPrivateField(injector, "useFieldSet");

        // The injector must be able to set the value regardless of JDK version
        FinalField instance = new FinalField();
        injector.inject(instance, 123);

        field.setAccessible(true);
        int actual = (int) field.get(instance);
        assertEquals("Final field should be updated to injected value", 123, actual);

        // Verify the internal strategy flags are consistent with the runtime
        if (isJdk17OrHigher()) {
            assertNotNull("On JDK 17+, varHandle should be used", varHandle);
            assertFalse("When varHandle is present, useFieldSet must be false", useFieldSet);
        } else {
            assertTrue("On JDK <17, fallback must use Field.set()", useFieldSet);
            assertNull("VarHandle should be null on JDK <17", varHandle);
        }
    }

    /* --------------------------------------------------------------
     * 3. Injection via a virtual method (MethodHandle to a setter method)
     * -------------------------------------------------------------- */
    @Test
    public void testCreateWithMethodNameInjection_andInject() throws Exception {
        Field field = WithSetter.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "setValue", "uniqueMethod");
        assertNotNull("Injector should be created when method exists", injector);

        WithSetter target = new WithSetter();
        injector.inject(target, 77);
        assertEquals("Virtual method should set the value", 77, target.getValue());
    }

    /* --------------------------------------------------------------
     * 4. create(...) returns null when the method name does not exist
     * -------------------------------------------------------------- */
    @Test
    public void testCreateWithInvalidMethodNameReturnsNull() throws Exception {
        Field field = WithSetter.class.getDeclaredField("value");
        Injector injector = Injector.create(field, "nonExistingMethod", "uniqueBad");
        assertNull("Injector should be null when the method cannot be found", injector);
    }

    /* --------------------------------------------------------------
     * 5. inject(null, ...) must throw JsonIoException with proper message
     * -------------------------------------------------------------- */
    @Test
    public void testInjectNullObjectThrowsJsonIoException() throws Exception {
        Field field = Simple.class.getField("value");
        Injector injector = Injector.create(field, "uniqueSimple");
        assertNotNull(injector);

        try {
            injector.inject(null, 1);
            fail("Expected JsonIoException when injecting into a null target");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain field name", ex.getMessage().contains("value"));
        }
    }

    /* --------------------------------------------------------------
     * 6. Verify accessor methods return expected metadata
     * -------------------------------------------------------------- */
    @Test
    public void testAccessorMethods() throws Exception {
        Field field = Simple.class.getField("value");
        Injector injector = Injector.create(field, "uniqueSimple");
        assertNotNull(injector);

        assertEquals("Field name must match", "value", injector.getName());
        assertEquals("Display name defaults to field name", "value", injector.getDisplayName());
        assertEquals("Unique field name must be preserved", "uniqueSimple", injector.getUniqueFieldName());
        assertEquals("Field type must be int", int.class, injector.getType());
        assertEquals("Generic type must be int", int.class, injector.getGenericType());
    }

    /* --------------------------------------------------------------
     * 7. Private helper to read private fields of Injector via reflection
     * -------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String name) throws Exception {
        Field f = Injector.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    /* --------------------------------------------------------------
     * 8. Detect JDK version (used for conditional assertions)
     * -------------------------------------------------------------- */
    private static boolean isJdk17OrHigher() {
        String version = System.getProperty("java.version");
        if (version.startsWith("1.")) {
            int v = Integer.parseInt(version.substring(2, 3));
            return v >= 17;
        }
        int dot = version.indexOf('.');
        int major = (dot != -1) ? Integer.parseInt(version.substring(0, dot)) : Integer.parseInt(version);
        return major >= 17;
    }
}
