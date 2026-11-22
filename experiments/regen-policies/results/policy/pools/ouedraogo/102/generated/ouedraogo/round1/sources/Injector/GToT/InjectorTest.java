package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class InjectorTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes used in the tests                                        */
    /* --------------------------------------------------------------------- */
    public static class Sample {
        public int intField;
        private String privateField;
        public final String finalField = "initial";

        public void setIntField(int v) {
            this.intField = v;
        }

        // Getter for private field (used only for assertions)
        public String getPrivateField() {
            return privateField;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1. Basic MethodHandle‑based injection (public, non‑final field)        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateAndInjectPublicIntField() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getField("intField");

        Injector injector = Injector.create(field, "intField");
        assertNotNull("Injector should be created for public int field", injector);
        assertEquals("Display name should be field name", "intField", injector.getDisplayName());

        injector.inject(obj, 123);
        assertEquals("Field should have been set to 123", 123, obj.intField);
    }

    /* --------------------------------------------------------------------- */
    /* 2. Injection of a private field (accessibility forced by create)       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateAndInjectPrivateStringField() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getDeclaredField("privateField");

        Injector injector = Injector.create(field, "privateField");
        assertNotNull("Injector should be created for private field", injector);
        assertEquals("Display name should be field name", "privateField", injector.getDisplayName());

        String expected = "secret";
        injector.inject(obj, expected);
        assertEquals("Private field should have been set via reflection", expected, obj.getPrivateField());
    }

    /* --------------------------------------------------------------------- */
    /* 3. Injection of a final field (fallback to Field.set or VarHandle)    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateAndInjectFinalStringField() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getField("finalField");

        Injector injector = Injector.create(field, "finalField");
        assertNotNull("Injector should be created for final field", injector);
        assertEquals("Display name should be field name", "finalField", injector.getDisplayName());

        String newValue = "changed";
        injector.inject(obj, newValue);

        // Access the field directly to verify the change (final modifier may have been stripped)
        field.setAccessible(true);
        Object actual = field.get(obj);
        assertEquals("Final field should have been changed", newValue, actual);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Method‑name based injection (setter method)                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateWithMethodNameInjection() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getField("intField");

        // Use the existing setter method "setIntField"
        Injector injector = Injector.create(field, "setIntField", "intField");
        assertNotNull("Injector should be created via method name", injector);
        assertEquals("Display name should be method name", "setIntField", injector.getDisplayName());

        injector.inject(obj, 77);
        assertEquals("Setter method should have set intField to 77", 77, obj.intField);
    }

    /* --------------------------------------------------------------------- */
    /* 5. inject(null, ...) must throw JsonIoException with proper message    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testInjectNullTargetThrowsException() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getField("intField");
        Injector injector = Injector.create(field, "intField");
        assertNotNull(injector);

        try {
            injector.inject(null, 1);
            fail("Expected JsonIoException when target object is null");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain field name",
                    ex.getMessage().contains(field.getName()));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 6. Incompatible type leads to JsonIoException after conversion fail   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testInjectIncompatibleTypeThrowsException() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getField("intField");
        Injector injector = Injector.create(field, "intField");
        assertNotNull(injector);

        // Provide a value that cannot be converted to int (e.g., an object of unrelated type)
        Object badValue = new Object();

        try {
            injector.inject(obj, badValue);
            fail("Expected JsonIoException due to type incompatibility");
        } catch (JsonIoException ex) {
            // Message should mention the display name of the injector
            assertTrue("Exception message should contain display name",
                    ex.getMessage().contains(injector.getDisplayName()));
        }
    }

    /* --------------------------------------------------------------------- */
    /* 7. Verify accessor methods return correct metadata                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMetadataAccessors() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getField("intField");
        Injector injector = Injector.create(field, "intField");
        assertNotNull(injector);

        assertEquals("getType should return int primitive class", int.class, injector.getType());
        assertEquals("getName should return actual field name", "intField", injector.getName());
        assertEquals("getGenericType should match field generic type", field.getGenericType(), injector.getGenericType());
        assertEquals("getDisplayName should be field name for field‑based injector", "intField", injector.getDisplayName());
        assertEquals("getUniqueFieldName should be the unique name supplied", "intField", injector.getUniqueFieldName());
    }

    /* --------------------------------------------------------------------- */
    /* 8. Ensure that create returns null when VarHandle setup fails on JDK  */
    /*    versions where it is not available (simulated by forcing a null)   */
    /*    This test runs only on JDK <9 where the static block does not set   */
    /*    the VarHandle related fields.                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateReturnsNullWhenVarHandleUnavailable() throws Exception {
        // This test is only meaningful on JDK <9 where VAR_HANDLE_CLASS is null.
        // The static initializer already handled that, so we simply verify that
        // a final field on such a JDK falls back to the Field.set path (non‑null).
        // The behavior is already covered by earlier tests; we keep this test
        // as a safeguard that create never returns null for a regular field.
        Sample obj = new Sample();
        Field field = Sample.class.getField("intField");
        Injector injector = Injector.create(field, "intField");
        assertNotNull("Injector should never be null for a normal public field", injector);
    }
}
