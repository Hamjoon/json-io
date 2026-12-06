package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class InjectorTest {

    /* -------------------------------------------------------------
       Helper classes used for the tests
       ------------------------------------------------------------- */

    /** Simple POJO with fields of various visibilities and a setter method. */
    public static class Sample {
        public int publicInt;
        private String privateString;
        static double staticDouble; // static field – should be ignored by create(Field,…)

        public Sample() {}

        public void setPrivateString(String s) {
            this.privateString = s;
        }

        public String getPrivateString() {
            return privateString;
        }
    }

    /** Class with a setter that takes a primitive type – used to test method‑based Injector creation. */
    public static class PrimitiveSetter {
        private int value;

        public void setValue(int v) {
            this.value = v;
        }

        public int getValue() {
            return value;
        }
    }

    /* -------------------------------------------------------------
       Tests for the static factory methods `create`
       ------------------------------------------------------------- */

    @Test
    public void testCreateFieldInjector_PublicField() throws Exception {
        Field f = Sample.class.getField("publicInt"); // public, non‑static
        Injector inj = Injector.create(f, "uniquePublicInt");
        assertNotNull("Injector should be created for a public, non‑static field.", inj);
        assertEquals("display name should be the field name.", "publicInt", inj.getDisplayName());
        assertEquals("unique field name should be the one supplied.", "uniquePublicInt", inj.getUniqueFieldName());
        assertEquals(int.class, inj.getType());
    }

    @Test
    public void testCreateFieldInjector_PrivateField_Accessible() throws Exception {
        Field f = Sample.class.getDeclaredField("privateString"); // private, non‑static
        // The field is not accessible; Injector.create should make it accessible.
        Injector inj = Injector.create(f, "uniquePrivateString");
        assertNotNull("Injector should be created for a private field after setAccessible.", inj);
        assertEquals("privateString", inj.getDisplayName());
        assertTrue("Field must be accessible after creation.", f.isAccessible());
    }

    @Test
    public void testCreateFieldInjector_StaticField_ReturnsNull() throws Exception {
        Field staticField = Sample.class.getDeclaredField("staticDouble");
        assertTrue("Field must be static.", Modifier.isStatic(staticField.getModifiers()));
        Injector inj = Injector.create(staticField, "uniqueStatic");
        assertNull("Injector.create should return null for static fields (they are not injectable).", inj);
    }

    @Test
    public void testCreateMethodInjector_ValidSetter() throws Exception {
        Field f = PrimitiveSetter.class.getDeclaredField("value");
        Injector inj = Injector.create(f, "setValue", "uniqueSetValue");
        assertNotNull("Injector should be created for a valid setter method.", inj);
        assertEquals("setValue", inj.getDisplayName());
        assertEquals("uniqueSetValue", inj.getUniqueFieldName());
        assertEquals(int.class, inj.getType());
    }

    @Test
    public void testCreateMethodInjector_InvalidMethod_ReturnsNull() throws Exception {
        Field f = PrimitiveSetter.class.getDeclaredField("value");
        // No method named "doesNotExist" – should return null.
        Injector inj = Injector.create(f, "doesNotExist", "uniqueBad");
        assertNull("Injector.create should return null when the method cannot be found.", inj);
    }

    /* -------------------------------------------------------------
       Tests for the `inject` instance method
       ------------------------------------------------------------- */

    @Test
    public void testInject_SetsPublicFieldSuccessfully() throws Exception {
        Sample obj = new Sample();
        Field f = Sample.class.getField("publicInt");
        Injector inj = Injector.create(f, "pubInt");
        inj.inject(obj, 42);
        assertEquals(42, obj.publicInt);
    }

    @Test
    public void testInject_UsesConverterWhenClassCastExceptionOccurs() throws Exception {
        // Field expects Integer, we pass a String that Converter can turn into Integer.
        class Wrapper {
            public Integer number;
        }
        Wrapper w = new Wrapper();
        Field f = Wrapper.class.getField("number");
        Injector inj = Injector.create(f, "num");
        // Force a ClassCastException by passing a String that is not assignable.
        inj.inject(w, "123");
        assertEquals(Integer.valueOf(123), w.number);
    }

    @Test
    public void testInject_ClassCastExceptionWithLinkedHashMapMessage_ThrowsJsonIoException() throws Exception {
        // Create a field of type String, then try to inject a LinkedHashMap.
        class BadTarget {
            public String text;
        }
        BadTarget bt = new BadTarget();
        Field f = BadTarget.class.getField("text");
        Injector inj = Injector.create(f, "txt");

        // The ClassCastException message generated by the JVM for this situation
        // contains the class name of the source object (LinkedHashMap).
        Map<String, Object> map = new HashMap<>();
        map.put("key", "value");

        try {
            inj.inject(bt, map);
            fail("Expected JsonIoException due to LinkedHashMap ClassCastException.");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to set field: text using txt"));
            assertTrue(e.getCause() instanceof ClassCastException);
            assertTrue(e.getCause().getMessage().contains("LinkedHashMap"));
        }
    }

    @Test(expected = JsonIoException.class)
    public void testInject_NullTargetObject_ThrowsJsonIoException() throws Exception {
        Field f = Sample.class.getField("publicInt");
        Injector inj = Injector.create(f, "pubInt");
        inj.inject(null, 10); // should throw JsonIoException
    }

    @Test
    public void testInject_ThrowableWrappedInJsonIoException() throws Exception {
        // Create a field of type final int to provoke IllegalAccessException on invoke.
        class FinalFieldClass {
            public final int immutable = 0;
        }
        FinalFieldClass obj = new FinalFieldClass();
        Field f = FinalFieldClass.class.getField("immutable");
        // Force a MethodHandle that will fail on invoke (e.g., by using a wrong handle).
        // We obtain a handle for a setter that does not exist, which will cause IllegalAccessException.
        MethodHandle bogusHandle = MethodHandles.lookup().unreflectSetter(f);
        Injector inj = new Injector(f, bogusHandle, "unique", "immutable");
        try {
            inj.inject(obj, 5);
            fail("Expected JsonIoException wrapping the underlying throwable.");
        } catch (JsonIoException e) {
            assertTrue(e.getMessage().contains("Unable to set field: immutable using immutable"));
            assertNotNull(e.getCause());
        }
    }

    /* -------------------------------------------------------------
       Simple getter tests – they are thin wrappers around the Field object.
       ------------------------------------------------------------- */

    @Test
    public void testGettersReturnCorrectMetadata() throws Exception {
        Field f = Sample.class.getDeclaredField("privateString");
        Injector inj = Injector.create(f, "uniquePrivateString");
        assertEquals(String.class, inj.getType());
        assertEquals("privateString", inj.getName());
        assertEquals(String.class, inj.getGenericType()); // generic type is the same for non‑parameterized fields
        assertEquals("privateString", inj.getDisplayName());
        assertEquals("uniquePrivateString", inj.getUniqueFieldName());
    }
}
