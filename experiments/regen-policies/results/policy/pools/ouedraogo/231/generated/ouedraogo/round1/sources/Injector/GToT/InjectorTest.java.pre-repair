package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class InjectorTest {

    /** Simple POJO used throughout the tests */
    public static class Sample {
        public int publicInt;
        private String privateString;
        private final int finalInt = 0;
        private static int staticInt = 0;

        public void setPrivateString(String v) {
            this.privateString = v;
        }

        public String getPrivateString() {
            return privateString;
        }

        public void setFinalInt(int v) {
            // deliberately empty – we will try to set the final field via Injector
        }

        public void setPublicInt(int v) {
            this.publicInt = v;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Tests for the static factory methods: create(Field, String)       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreatePublicField_MethodHandleInjection() throws Exception {
        Field f = Sample.class.getField("publicInt"); // public field
        Injector inj = Injector.create(f, "publicInt");
        assertNotNull("Injector should be created for a public field", inj);
        assertFalse("Should use MethodHandle, not Field.set()", getUseFieldSet(inj));

        Sample s = new Sample();
        inj.inject(s, 42);
        assertEquals(42, s.publicInt);
    }

    @Test
    public void testCreatePrivateField_AccessibleInjection() throws Exception {
        Field f = Sample.class.getDeclaredField("privateString"); // private field
        Injector inj = Injector.create(f, "privateString");
        assertNotNull("Injector should be created for a private field", inj);
        assertFalse("Should use MethodHandle after making field accessible", getUseFieldSet(inj));

        Sample s = new Sample();
        inj.inject(s, "hello");
        assertEquals("hello", s.getPrivateString());
    }

    @Test
    public void testCreateFinalField_FallbackOrVarHandle() throws Exception {
        Field f = Sample.class.getDeclaredField("finalInt"); // final field
        Injector inj = Injector.create(f, "finalInt");
        assertNotNull("Injector should be created for a final field", inj);

        Sample s = new Sample();
        // The field is final, we try to set it via Injector – should succeed on JDK 8‑16 via Field.set()
        // or via VarHandle on JDK 17+.  Verify the value changes.
        inj.inject(s, 99);
        // Use reflection to read the final field value
        f.setAccessible(true);
        int value = (int) f.getInt(s);
        assertEquals(99, value);
    }

    @Test
    public void testCreateWithMethodName_ValidSetter() throws Exception {
        Field f = Sample.class.getDeclaredField("publicInt");
        Injector inj = Injector.create(f, "setPublicInt", "publicInt");
        assertNotNull("Injector should be created using method name", inj);
        assertFalse("Should use MethodHandle for method injection", getUseFieldSet(inj));

        Sample s = new Sample();
        inj.inject(s, 123);
        assertEquals(123, s.publicInt);
    }

    @Test
    public void testCreateWithMethodName_InvalidMethod() throws Exception {
        Field f = Sample.class.getDeclaredField("publicInt");
        Injector inj = Injector.create(f, "nonExistentMethod", "publicInt");
        assertNull("Injector should be null when method does not exist", inj);
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Tests for the instance method inject(Object, Object)               */
    /* --------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testInject_NullTargetObject_ThrowsException() throws Exception {
        Field f = Sample.class.getField("publicInt");
        Injector inj = Injector.create(f, "publicInt");
        assertNotNull(inj);
        inj.inject(null, 10); // should throw JsonIoException
    }

    @Test
    public void testInject_ClassCastException_WithConversion() throws Exception {
        // publicInt is an int; we pass a String that can be converted to int.
        Field f = Sample.class.getField("publicInt");
        Injector inj = Injector.create(f, "publicInt");
        assertNotNull(inj);
        Sample s = new Sample();

        inj.inject(s, "55"); // Converter should turn "55" into Integer 55
        assertEquals(55, s.publicInt);
    }

    @Test
    public void testInject_ClassCastException_Unconvertible() throws Exception {
        // Pass a Map that cannot be converted to int – expect JsonIoException
        Field f = Sample.class.getField("publicInt");
        Injector inj = Injector.create(f, "publicInt");
        assertNotNull(inj);
        Sample s = new Sample();

        try {
            Map<String, Object> badValue = new HashMap<>();
            badValue.put("key", "value");
            inj.inject(s, badValue);
            fail("Expected JsonIoException due to unconvertible type");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to set field"));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Tests for the simple accessor methods                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAccessorMethods() throws Exception {
        Field f = Sample.class.getDeclaredField("privateString");
        Injector inj = Injector.create(f, "privateString");
        assertNotNull(inj);

        assertEquals("privateString", inj.getName());
        assertEquals(String.class, inj.getType());
        assertEquals(f.getGenericType(), inj.getGenericType());
        assertEquals("privateString", inj.getDisplayName());
        assertEquals("privateString", inj.getUniqueFieldName());
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Helper to read the private flag useFieldSet via reflection         */
    /* --------------------------------------------------------------------- */

    /**
     * Uses reflection to read the private {@code useFieldSet} flag from an {@link Injector}
     * instance.  This is required only for test assertions; production code never
     * accesses this field.
     */
    private static boolean getUseFieldSet(Injector injector) throws Exception {
        java.lang.reflect.Field flag = Injector.class.getDeclaredField("useFieldSet");
        flag.setAccessible(true);
        return flag.getBoolean(injector);
    }
}
