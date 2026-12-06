package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class InjectorTest {

    /** Simple POJO used by the tests */
    public static class TestClass {
        public int publicInt;
        public final String finalString = "original";
        private int privateInt;

        public void setPrivateInt(int v) {
            this.privateInt = v;
        }

        public int getPrivateInt() {
            return privateInt;
        }

        public String getFinalString() {
            return finalString;
        }
    }

    /** Helper to read the private static flag that tells us whether we are on JDK 17+. */
    private static boolean isJdk17OrHigher() throws Exception {
        Field f = Injector.class.getDeclaredField("IS_JDK17_OR_HIGHER");
        f.setAccessible(true);
        return f.getBoolean(null);
    }

    /** Helper to read the private flag that indicates the injector is using Field.set(). */
    private static boolean usesFieldSet(Injector injector) throws Exception {
        Field f = Injector.class.getDeclaredField("useFieldSet");
        f.setAccessible(true);
        return f.getBoolean(injector);
    }

    /** Helper to read the private flag that indicates the injector is using a VarHandle. */
    private static Object getVarHandle(Injector injector) throws Exception {
        Field f = Injector.class.getDeclaredField("varHandle");
        f.setAccessible(true);
        return f.get(injector);
    }

    /** -----------------------------------------------------------------------
     *  1.  Test normal MethodHandle‑based injection for a non‑final, public field.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateMethodHandleInjection_setsPublicInt() throws Exception {
        Field field = TestClass.class.getDeclaredField("publicInt");
        Injector injector = Injector.create(field, "uid1");
        assertNotNull("Injector should be created", injector);
        assertFalse("Should not be using Field.set()", usesFieldSet(injector));
        assertNull("VarHandle should be null on JDK <17", getVarHandle(injector));

        TestClass instance = new TestClass();
        injector.inject(instance, 123);
        assertEquals("publicInt should be set via MethodHandle", 123, instance.publicInt);
    }

    /** -----------------------------------------------------------------------
     *  2.  Test injection of a final field on JDK 8‑16 (fallback to Field.set()).
     *      On JDK 17+ the code will try to use a VarHandle – we verify that path as
     *      well, but the observable behaviour (field value changes) is the same.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateFinalFieldInjection_updatesFinalString() throws Exception {
        Field field = TestClass.class.getDeclaredField("finalString");
        Injector injector = Injector.create(field, "uid2");
        assertNotNull("Injector should be created for final field", injector);

        if (isJdk17OrHigher()) {
            // JDK 17+ uses a VarHandle; ensure it is present.
            assertNotNull("VarHandle should be available on JDK 17+", getVarHandle(injector));
        } else {
            // JDK 8‑16 falls back to Field.set() after stripping the final modifier.
            assertTrue("Should be using Field.set() on pre‑JDK 17", usesFieldSet(injector));
        }

        TestClass instance = new TestClass();
        injector.inject(instance, "changed");
        assertEquals("finalString should be changed despite being final", "changed", instance.getFinalString());
    }

    /** -----------------------------------------------------------------------
     *  3.  Test creation of an injector that uses a setter method (MethodHandle for
     *      a virtual method).  The field is private and the method is public.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateMethodBasedInjector_setsPrivateIntViaMethod() throws Exception {
        Field field = TestClass.class.getDeclaredField("privateInt");
        Injector injector = Injector.create(field, "setPrivateInt", "uid3");
        assertNotNull("Method‑based injector should be created", injector);
        assertFalse("Method‑based injector should not use Field.set()", usesFieldSet(injector));

        TestClass instance = new TestClass();
        injector.inject(instance, 77);
        assertEquals("privateInt should be set via the setter method", 77, instance.getPrivateInt());
    }

    /** -----------------------------------------------------------------------
     *  4.  Verify that inject(null, …) throws a JsonIoException with the expected
     *      message fragment.
     *  ----------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testInject_nullTargetObject_throwsException() throws Exception {
        Field field = TestClass.class.getDeclaredField("publicInt");
        Injector injector = Injector.create(field, "uid4");
        injector.inject(null, 10); // should throw
    }

    /** -----------------------------------------------------------------------
     *  5.  Test the ClassCastException conversion path.  We inject a String into an
     *      int field – the MethodHandle will throw ClassCastException, the code
     *      catches it and uses Converter.convert to turn the String into an int.
     *      After conversion the field must contain the numeric value.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testInject_classCastException_isConverted() throws Exception {
        Field field = TestClass.class.getDeclaredField("publicInt");
        Injector injector = Injector.create(field, "uid5");
        TestClass instance = new TestClass();

        injector.inject(instance, "456"); // String that can be converted to int
        assertEquals("publicInt should contain the converted int value", 456, instance.publicInt);
    }

    /** -----------------------------------------------------------------------
     *  6.  Simulate a broken VarHandle environment (lookup or method missing).  By
     *      temporarily clearing the cached reflective Method objects we force the
     *      factory to fall back to the normal MethodHandle path.  The injector
     *      must still be usable.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateWhenVarHandleSetupFails_fallsBackToMethodHandle() throws Exception {
        // Save original static reflective objects.
        Field lookupField = Injector.class.getDeclaredField("LOOKUP");
        Field privateLookupMethodField = Injector.class.getDeclaredField("PRIVATE_LOOKUP_IN_METHOD");
        Field findVarHandleMethodField = Injector.class.getDeclaredField("FIND_VAR_HANDLE_METHOD");
        Field varHandleSetMethodField = Injector.class.getDeclaredField("VAR_HANDLE_SET_METHOD");

        lookupField.setAccessible(true);
        privateLookupMethodField.setAccessible(true);
        findVarHandleMethodField.setAccessible(true);
        varHandleSetMethodField.setAccessible(true);

        Object origLookup = lookupField.get(null);
        Object origPrivLookup = privateLookupMethodField.get(null);
        Object origFindVar = findVarHandleMethodField.get(null);
        Object origVarSet = varHandleSetMethodField.get(null);

        try {
            // Null out the reflective cache to simulate failure.
            lookupField.set(null, null);
            privateLookupMethodField.set(null, null);
            findVarHandleMethodField.set(null, null);
            varHandleSetMethodField.set(null, null);

            Field field = TestClass.class.getDeclaredField("publicInt");
            Injector injector = Injector.create(field, "uid6");
            assertNotNull("Injector should still be created when VarHandle setup fails", injector);
            assertNull("VarHandle should be null because setup failed", getVarHandle(injector));

            TestClass instance = new TestClass();
            injector.inject(instance, 999);
            assertEquals("Injection must still work via MethodHandle fallback", 999, instance.publicInt);
        } finally {
            // Restore original static fields so other tests are not affected.
            lookupField.set(null, origLookup);
            privateLookupMethodField.set(null, origPrivLookup);
            findVarHandleMethodField.set(null, origFindVar);
            varHandleSetMethodField.set(null, origVarSet);
        }
    }
}
