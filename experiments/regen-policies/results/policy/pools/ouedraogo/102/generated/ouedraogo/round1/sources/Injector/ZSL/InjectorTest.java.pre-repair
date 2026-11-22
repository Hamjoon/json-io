package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.junit.Before;
import org.junit.Assume;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import static org.junit.Assert.*;

public class InjectorTest {

    private static class Sample {
        public int intField;
        private String privateField;
        public final double finalField = 0.0;
        private List<String> genericList;

        public void setIntField(int value) {
            this.intField = value;
        }

        public void setPrivateField(String value) {
            this.privateField = value;
        }
    }

    private static class ConverterTest {
        public Integer number;
    }

    private static final boolean IS_JDK17_OR_HIGHER;
    private static final Object LOOKUP;
    private static final Method PRIVATE_LOOKUP_IN_METHOD;
    private static final Method FIND_VAR_HANDLE_METHOD;
    private static final Method VAR_HANDLE_SET_METHOD;

    static {
        try {
            Field fIsJdk17 = Injector.class.getDeclaredField("IS_JDK17_OR_HIGHER");
            fIsJdk17.setAccessible(true);
            IS_JDK17_OR_HIGHER = (boolean) fIsJdk17.get(null);

            Field fLookup = Injector.class.getDeclaredField("LOOKUP");
            fLookup.setAccessible(true);
            LOOKUP = fLookup.get(null);

            Field fPrivLookup = Injector.class.getDeclaredField("PRIVATE_LOOKUP_IN_METHOD");
            fPrivLookup.setAccessible(true);
            PRIVATE_LOOKUP_IN_METHOD = (Method) fPrivLookup.get(null);

            Field fFindVar = Injector.class.getDeclaredField("FIND_VAR_HANDLE_METHOD");
            fFindVar.setAccessible(true);
            FIND_VAR_HANDLE_METHOD = (Method) fFindVar.get(null);

            Field fVarSet = Injector.class.getDeclaredField("VAR_HANDLE_SET_METHOD");
            fVarSet.setAccessible(true);
            VAR_HANDLE_SET_METHOD = (Method) fVarSet.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Before
    public void ensureAccessible() {
        // Ensure we can access private fields in test classes
        for (Field f : Sample.class.getDeclaredFields()) {
            f.setAccessible(true);
        }
    }

    @Test
    public void testCreatePublicField_UsesMethodHandleAndInjectsValue() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(field, "intFieldUnique");
        assertNotNull("Injector should be created for public field", injector);
        // verify injector is using MethodHandle (varHandle == null && useFieldSet == false)
        Field varHandleField = Injector.class.getDeclaredField("varHandle");
        varHandleField.setAccessible(true);
        assertNull("VarHandle should be null for JDK8-16 MethodHandle path", varHandleField.get(injector));
        Field useFieldSet = Injector.class.getDeclaredField("useFieldSet");
        useFieldSet.setAccessible(true);
        assertFalse("useFieldSet should be false for MethodHandle path", (boolean) useFieldSet.get(injector));

        injector.inject(obj, 42);
        assertEquals("Value should be injected via MethodHandle", 42, obj.intField);
    }

    @Test
    public void testCreatePrivateField_InjectsValueUsingAccessibleSet() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getDeclaredField("privateField");
        Injector injector = Injector.create(field, "privateFieldUnique");
        assertNotNull("Injector should be created for private field", injector);
        injector.inject(obj, "secret");
        // read back via reflection
        field.setAccessible(true);
        assertEquals("Private field should be set", "secret", field.get(obj));
    }

    @Test
    public void testInjectNullObjectThrowsJsonIoException() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(field, "intFieldUnique");
        assertNotNull(injector);
        try {
            injector.inject(null, 10);
            fail("Expected JsonIoException when injecting into null object");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Attempting to set field"));
        }
    }

    @Test
    public void testInjectWithIncompatibleTypeTriggersConversion() throws Exception {
        ConverterTest obj = new ConverterTest();
        Field field = ConverterTest.class.getDeclaredField("number");
        Injector injector = Injector.create(field, "numberUnique");
        assertNotNull(injector);
        // Pass a String that can be converted to Integer
        injector.inject(obj, "123");
        assertEquals("Converter should turn string into Integer", Integer.valueOf(123), obj.number);
    }

    @Test
    public void testInjectWithUnconvertibleValueThrowsJsonIoException() throws Exception {
        ConverterTest obj = new ConverterTest();
        Field field = ConverterTest.class.getDeclaredField("number");
        Injector injector = Injector.create(field, "numberUnique");
        assertNotNull(injector);
        try {
            injector.inject(obj, new Object()); // Object cannot be converted to Integer
            fail("Expected JsonIoException due to conversion failure");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to set field"));
        }
    }

    @Test
    public void testCreateMethodBasedInjector_InjectCallsSetter() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(field, "setIntField", "methodInjectorUnique");
        assertNotNull("Method based injector should be created", injector);
        injector.inject(obj, 77);
        assertEquals("Setter method should have been called", 77, obj.intField);
    }

    @Test
    public void testGetterMethodsReturnCorrectValues() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(field, "intFieldUnique");
        assertEquals("Field name getter", "intField", injector.getName());
        assertEquals("Display name getter", "intField", injector.getDisplayName());
        assertEquals("Unique field name getter", "intFieldUnique", injector.getUniqueFieldName());
        assertEquals("Field type getter", int.class, injector.getType());
        assertEquals("Generic type getter", int.class, injector.getGenericType());
    }

    @Test
    public void testCreateFinalFieldInjectionWorks() throws Exception {
        Sample obj = new Sample();
        Field field = Sample.class.getDeclaredField("finalField");
        // Ensure field is accessible (setAccessible may succeed)
        Injector injector = Injector.create(field, "finalFieldUnique");
        assertNotNull("Injector should be created for final field", injector);
        // Try to inject a new value
        injector.inject(obj, 3.1415);
        // Verify the value was set
        field.setAccessible(true);
        assertEquals("Final field should have new value", 3.1415, field.getDouble(obj), 0.0001);
    }

    @Test
    public void testVarHandleInjectionIfAvailable() throws Exception {
        Assume.assumeTrue("VarHandle support requires JDK 17+ and reflection setup", IS_JDK17_OR_HIGHER);
        Assume.assumeTrue("VarHandle reflective methods must be present", PRIVATE_LOOKUP_IN_METHOD != null && FIND_VAR_HANDLE_METHOD != null && VAR_HANDLE_SET_METHOD != null && LOOKUP != null);
        // Use a private field to force the fallback path that uses VarHandle on JDK 17+
        Sample obj = new Sample();
        Field field = Sample.class.getDeclaredField("privateField");
        // Force setAccessible to fail by resetting accessible flag and using a security manager is not feasible;
        // Instead, we directly invoke the private createWithVarHandle via reflection to obtain a VarHandle injector.
        Method createWithVarHandle = Injector.class.getDeclaredMethod("createWithVarHandle", Field.class, String.class);
        createWithVarHandle.setAccessible(true);
        Injector injector = (Injector) createWithVarHandle.invoke(null, field, "varHandleUnique");
        assertNotNull("VarHandle based injector should be created", injector);
        // Verify internal varHandle is non‑null
        Field varHandleField = Injector.class.getDeclaredField("varHandle");
        varHandleField.setAccessible(true);
        assertNotNull("VarHandle field should be set", varHandleField.get(injector));
        // Perform injection
        injector.inject(obj, "viaVarHandle");
        field.setAccessible(true);
        assertEquals("Value should be set via VarHandle", "viaVarHandle", field.get(obj));
    }

    @Test
    public void testGetJavaVersionParsing() throws Exception {
        // Access private static getJavaVersion via reflection
        Method method = Injector.class.getDeclaredMethod("getJavaVersion");
        method.setAccessible(true);
        int version = (int) method.invoke(null);
        // Verify that the returned version matches the system property parsing logic
        String sys = System.getProperty("java.version");
        int expected;
        if (sys.startsWith("1.")) {
            expected = Integer.parseInt(sys.substring(2, 3));
        } else {
            int dot = sys.indexOf('.');
            expected = dot != -1 ? Integer.parseInt(sys.substring(0, dot)) : Integer.parseInt(sys);
        }
        assertEquals("Parsed Java version should match expectation", expected, version);
    }
}
