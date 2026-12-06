package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.util.HashMap;

import static org.junit.Assert.*;

public class InjectorTest {

    /** Simple POJO used for the tests */
    public static class Sample {
        public int intField;
        private String privateField;

        public void setIntField(int v) {
            this.intField = v;
        }

        public void setPrivateField(String s) {
            this.privateField = s;
        }
    }

    /* --------------------------------------------------------------
     *  Tests for the static factory methods
     * -------------------------------------------------------------- */

    @Test
    public void testCreateFieldInjector_privateField_success() throws Exception {
        Field f = Sample.class.getDeclaredField("privateField");
        Injector inj = Injector.create(f, "uniquePrivate");
        assertNotNull("Injector should be created for a private, non‑static field", inj);
        assertEquals("privateField", inj.getName());
        assertEquals("uniquePrivate", inj.getUniqueFieldName());
        assertEquals("privateField", inj.getDisplayName());
        assertEquals(String.class, inj.getType());
    }

    @Test
    public void testCreateFieldInjector_nullWhenMethodNotFound() throws Exception {
        // The method name does not exist, so the factory must return null
        Field f = Sample.class.getDeclaredField("intField");
        Injector inj = Injector.create(f, "nonExistentMethod", "unique");
        assertNull("Injector should be null when the setter method cannot be found", inj);
    }

    @Test
    public void testCreateMethodInjector_success() throws Exception {
        Field f = Sample.class.getDeclaredField("intField");
        Injector inj = Injector.create(f, "setIntField", "uniqueMethod");
        assertNotNull("Injector should be created when a matching method exists", inj);
        assertEquals("intField", inj.getName());
        assertEquals("uniqueMethod", inj.getUniqueFieldName());
        assertEquals("setIntField", inj.getDisplayName());
        assertEquals(int.class, inj.getType());
    }

    /* --------------------------------------------------------------
     *  Tests for the inject(...) method – happy path
     * -------------------------------------------------------------- */

    @Test
    public void testInject_fieldInjection_happyPath() throws Exception {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("privateField");
        Injector inj = Injector.create(f, "uniquePrivate");
        assertNotNull(inj);

        inj.inject(s, "hello world");

        // Verify the private field now holds the injected value
        f.setAccessible(true);
        Object value = f.get(s);
        assertEquals("hello world", value);
    }

    @Test
    public void testInject_methodInjection_happyPath() throws Exception {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("intField");
        Injector inj = Injector.create(f, "setIntField", "uniqueMethod");
        assertNotNull(inj);

        inj.inject(s, 42);

        assertEquals(42, s.intField);
    }

    /* --------------------------------------------------------------
     *  Tests for the inject(...) method – error handling
     * -------------------------------------------------------------- */

    @Test(expected = JsonIoException.class)
    public void testInject_nullTargetObject_throwsJsonIoException() throws Exception {
        Field f = Sample.class.getDeclaredField("intField");
        Injector inj = Injector.create(f, "uniqueInt");
        assertNotNull(inj);
        inj.inject(null, 10); // should throw JsonIoException
    }

    @Test
    public void testInject_classCastExceptionWithConversion_success() throws Exception {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("intField");
        Injector inj = Injector.create(f, "uniqueInt");
        assertNotNull(inj);

        // Pass a String that cannot be directly assigned; the injector should convert it to int
        inj.inject(s, "123");

        assertEquals(123, s.intField);
    }

    @Test
    public void testInject_classCastExceptionWithConversion_failure() throws Exception {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("intField");
        Injector inj = Injector.create(f, "uniqueInt");
        assertNotNull(inj);

        // Pass an object that cannot be converted to int (e.g., a HashMap)
        HashMap<String, String> badValue = new HashMap<>();
        badValue.put("a", "b");

        try {
            inj.inject(s, badValue);
            fail("Expected JsonIoException because conversion should fail");
        } catch (JsonIoException e) {
            // Expected path – verify that the message mentions the field name
            assertTrue(e.getMessage().contains("intField"));
        }
    }

    /* --------------------------------------------------------------
     *  Tests for the accessor methods
     * -------------------------------------------------------------- */

    @Test
    public void testAccessorMethods() throws Exception {
        Field f = Sample.class.getDeclaredField("privateField");
        Injector inj = Injector.create(f, "uniquePrivate");
        assertNotNull(inj);

        assertEquals(String.class, inj.getType());
        assertEquals("privateField", inj.getName());
        assertEquals("privateField", inj.getDisplayName());
        assertEquals("uniquePrivate", inj.getUniqueFieldName());
        assertEquals(f.getGenericType(), inj.getGenericType());
    }
}
