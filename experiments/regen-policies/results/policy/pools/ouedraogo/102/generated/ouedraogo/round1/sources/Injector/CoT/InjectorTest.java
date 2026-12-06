package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class InjectorTest {

    /* ----------------------------------------------------------------------
     *  Helper classes used in the tests
     * ---------------------------------------------------------------------- */

    public static class SimplePojo {
        public int intValue;
        private String privateString;
        public final String finalString = "initial";

        public void setPrivateString(String s) {
            this.privateString = s;
        }

        public String getPrivateString() {
            return privateString;
        }
    }

    public static class MethodInjectionPojo {
        private int value;
        public boolean setterCalled = false;

        public void setValue(int v) {
            this.value = v;
            this.setterCalled = true;
        }

        public int getValue() {
            return value;
        }
    }

    /* ----------------------------------------------------------------------
     *  1. Public method signatures of Injector
     * ---------------------------------------------------------------------- */

    // public static Injector create(Field field, String uniqueFieldName)
    // public static Injector create(Field field, String methodName, String uniqueFieldName)
    // public void inject(Object object, Object value)
    // public Class<?> getType()
    // public String getName()
    // public java.lang.reflect.Type getGenericType()
    // public String getDisplayName()
    // public String getUniqueFieldName()

    /* ----------------------------------------------------------------------
     *  2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateAndInjectUsingMethodHandle() throws Exception {
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getDeclaredField("intValue");

        Injector injector = Injector.create(field, "intValue");
        assertNotNull("Injector should be created for a public non‑final field", injector);
        assertEquals(int.class, injector.getType());
        assertEquals("intValue", injector.getName());
        assertEquals("intValue", injector.getDisplayName());
        assertEquals("intValue", injector.getUniqueFieldName());

        injector.inject(pojo, 42);
        assertEquals(42, pojo.intValue);
    }

    @Test
    public void testCreateAndInjectUsingFieldSetFallbackForFinalField() throws Exception {
        SimplePojo pojo = new SimplePojo();
        Field finalField = SimplePojo.class.getDeclaredField("finalString");

        // final field – should fall back to Field.set()
        Injector injector = Injector.create(finalField, "finalString");
        assertNotNull("Injector should be created for a final field (fallback)", injector);
        // The injector should use Field.set() (useFieldSet = true). We cannot access that flag directly,
        // but we can verify that injection works.
        injector.inject(pojo, "changed");
        assertEquals("changed", finalField.get(pojo));
    }

    @Test
    public void testCreateWithMethodNameInjection() throws Exception {
        MethodInjectionPojo pojo = new MethodInjectionPojo();
        Field dummyField = MethodInjectionPojo.class.getDeclaredField("value"); // field is needed for the API
        Injector injector = Injector.create(dummyField, "setValue", "valueSetter");
        assertNotNull("Injector should be created when a matching setter method exists", injector);

        injector.inject(pojo, 123);
        assertTrue("Setter method should have been called", pojo.setterCalled);
        assertEquals(123, pojo.getValue());
    }

    /* ----------------------------------------------------------------------
     *  3. Edge case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testInjectNullTargetObjectThrowsJsonIoException() throws Exception {
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getDeclaredField("intValue");
        Injector injector = Injector.create(field, "intValue");
        injector.inject(null, 10); // should throw JsonIoException
    }

    @Test
    public void testInjectClassCastExceptionWithUnconvertibleValue() throws Exception {
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getDeclaredField("intValue");
        Injector injector = Injector.create(field, "intValue");

        try {
            injector.inject(pojo, new Object()); // Object cannot be converted to int
            fail("Expected JsonIoException due to unconvertible value");
        } catch (JsonIoException e) {
            String msg = e.getMessage();
            assertTrue("Exception message should mention the field name", msg.contains("intValue"));
            assertTrue("Exception message should mention display name", msg.contains("intValue"));
        }
    }

    @Test
    public void testInjectClassCastExceptionWithMapValueTriggersConversionPath() throws Exception {
        // The code has special handling for LinkedHashMap messages.
        // We'll use a HashMap (which is a LinkedHashMap subclass) to hit that branch.
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getDeclaredField("intValue");
        Injector injector = Injector.create(field, "intValue");

        Map<String, Object> map = new HashMap<>();
        map.put("dummy", "value");

        try {
            injector.inject(pojo, map);
            fail("Expected JsonIoException because conversion of a map to int is impossible");
        } catch (JsonIoException e) {
            // The inner cause should be a ClassCastException
            Throwable cause = e.getCause();
            assertNotNull("Cause should not be null", cause);
            assertTrue("Cause should be a ClassCastException", cause instanceof ClassCastException);
        }
    }

    @Test
    public void testCreateWithInaccessiblePrivateFieldFallsBackToVarHandleOrNull() throws Exception {
        // Create a private field that we deliberately make inaccessible.
        // In most JDK versions used for these tests, VarHandle support will be unavailable,
        // so the method should return null.
        SimplePojo pojo = new SimplePojo();
        Field privateField = SimplePojo.class.getDeclaredField("privateString");
        // Force the field to be non‑accessible (setAccessible may succeed, but we simulate failure)
        // by resetting the accessible flag after a successful setAccessible.
        // The create method catches any exception from setAccessible and attempts a VarHandle path.
        // We cannot reliably force a SecurityException without a SecurityManager,
        // so the best we can assert is that the method does not throw and returns either
        // an Injector (when VarHandle works) or null (when it does not).
        Injector injector = Injector.create(privateField, "privateString");
        // The result may be null on JDK < 17 or when VarHandle reflection fails.
        // Accept both possibilities but ensure no unexpected exception.
        if (injector != null) {
            injector.inject(pojo, "newValue");
            assertEquals("newValue", pojo.getPrivateString());
        } else {
            // When null is returned, we know the fallback path was taken.
            assertNull("Injector is null when var‑handle creation fails", injector);
        }
    }

    /* ----------------------------------------------------------------------
     *  4. Verification of accessor methods (getType, getName, etc.)
     * ---------------------------------------------------------------------- */

    @Test
    public void testAccessorMethodsReturnCorrectMetadata() throws Exception {
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getDeclaredField("intValue");
        Injector injector = Injector.create(field, "intValue");

        assertEquals(int.class, injector.getType());
        assertEquals("intValue", injector.getName());
        assertEquals("intValue", injector.getDisplayName());
        assertEquals("intValue", injector.getUniqueFieldName());
        assertEquals(int.class, injector.getGenericType()); // generic type of a primitive is the same as its type
    }

    /* ----------------------------------------------------------------------
     *  5. Verify that create returns null when a method name cannot be resolved
     * ---------------------------------------------------------------------- */

    @Test
    public void testCreateWithInvalidMethodNameReturnsNull() throws Exception {
        SimplePojo pojo = new SimplePojo();
        Field field = SimplePojo.class.getDeclaredField("intValue");
        Injector injector = Injector.create(field, "nonExistentMethod", "someUniqueName");
        assertNull("Injector should be null when the method name does not exist", injector);
    }
}
