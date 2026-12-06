package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class InjectorTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used by the tests
     *  ----------------------------------------------------------------------- */
    public static class Sample {
        private int intField;
        private String strField;
        private final Map<String, String> mapField = new HashMap<>();

        public void setStrField(String value) {
            this.strField = value;
        }

        public int getIntField() {
            return intField;
        }

        public String getStrField() {
            return strField;
        }

        public Map<String, String> getMapField() {
            return mapField;
        }
    }

    /** -----------------------------------------------------------------------
     *  1.  Test the static factory method create(Field, String) – happy path
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateFieldInjector_HappyPath() throws Exception {
        Field f = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(f, "uniqueInt");
        assertNotNull("Injector should be created for a private non‑static field", injector);
        assertEquals("intField", injector.getName());
        assertEquals("uniqueInt", injector.getUniqueFieldName());
        assertEquals("intField", injector.getDisplayName());
        assertEquals(int.class, injector.getType());
    }

    /** -----------------------------------------------------------------------
     *  2.  Test the static factory method create(Field, String) – inaccessible field
     *      (the method should make the field accessible and still succeed)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateFieldInjector_InaccessibleField() throws Exception {
        Field f = Sample.class.getDeclaredField("strField");
        // ensure the field is not accessible before the call
        f.setAccessible(false);
        Injector injector = Injector.create(f, "uniqueStr");
        assertNotNull("Injector should be created even if the field was not accessible", injector);
        assertTrue("Field should be made accessible", f.isAccessible());
    }

    /** -----------------------------------------------------------------------
     *  3.  Test the static factory method create(Field, String) – non‑existent setter
     *      (should return null)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateFieldInjector_NullWhenCannotAccess() throws Exception {
        // Use a static final field (cannot be set via unreflectSetter)
        Field f = Sample.class.getDeclaredField("mapField");
        Injector injector = Injector.create(f, "uniqueMap");
        // The underlying library will return null because the field is final
        assertNull("Injector should be null for a final field that cannot be set", injector);
    }

    /** -----------------------------------------------------------------------
     *  4.  Test the static factory method create(Field, String, String) – happy path
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateMethodInjector_HappyPath() throws Exception {
        Field f = Sample.class.getDeclaredField("strField");
        Injector injector = Injector.create(f, "setStrField", "uniqueMethod");
        assertNotNull("Injector should be created using a public setter method", injector);
        assertEquals("setStrField", injector.getDisplayName());
        assertEquals("strField", injector.getName());
    }

    /** -----------------------------------------------------------------------
     *  5.  Test the static factory method create(Field, String, String) – method not found
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCreateMethodInjector_MethodNotFound() throws Exception {
        Field f = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(f, "nonExistentMethod", "uniq");
        assertNull("Injector should be null when the method does not exist", injector);
    }

    /** -----------------------------------------------------------------------
     *  6.  Test inject(Object, Object) – normal injection of a compatible type
     *  ----------------------------------------------------------------------- */
    @Test
    public void testInject_NormalInjection() throws Exception {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(f, "uniqueInt");
        assertNotNull(injector);
        injector.inject(s, 123);
        assertEquals(123, s.getIntField());
    }

    /** -----------------------------------------------------------------------
     *  7.  Test inject(Object, Object) – injection via method handle (setter method)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testInject_UsingMethodSetter() throws Exception {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("strField");
        Injector injector = Injector.create(f, "setStrField", "uniqueMethod");
        assertNotNull(injector);
        injector.inject(s, "hello");
        assertEquals("hello", s.getStrField());
    }

    /** -----------------------------------------------------------------------
     *  8.  Test inject(Object, Object) – null target object should throw JsonIoException
     *  ----------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testInject_NullTargetObject() throws Exception {
        Field f = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(f, "uniqueInt");
        assertNotNull(injector);
        injector.inject(null, 5); // should throw
    }

    /** -----------------------------------------------------------------------
     *  9.  Test inject(Object, Object) – ClassCastException path with conversion fallback
     *      Pass a String where the field expects an Integer; Converter should convert.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testInject_ClassCastExceptionWithConversion() throws Exception {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("intField");
        Injector injector = Injector.create(f, "uniqueInt");
        assertNotNull(injector);
        // Pass a String – the first invoke will cause ClassCastException,
        // the fallback should convert the String to Integer and set the field.
        injector.inject(s, "456");
        assertEquals(456, s.getIntField());
    }

    /** -----------------------------------------------------------------------
     *  10. Test inject(Object, Object) – ClassCastException that cannot be recovered,
     *       leading to JsonIoException.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testInject_UnrecoverableClassCastException() throws Exception {
        Sample s = new Sample();
        // Use a field that holds a Map; pass an incompatible type (Integer)
        Field f = Sample.class.getDeclaredField("mapField");
        Injector injector = Injector.create(f, "uniqueMap");
        assertNotNull(injector);
        try {
            injector.inject(s, 99);
            fail("Expected JsonIoException because conversion of Integer to Map is not possible");
        } catch (JsonIoException ex) {
            // Expected path – the message should contain the field name
            assertTrue(ex.getMessage().contains("mapField"));
        }
    }

    /** -----------------------------------------------------------------------
     *  11. Verify accessor methods return correct metadata
     *  ----------------------------------------------------------------------- */
    @Test
    public void testMetadataAccessors() throws Exception {
        Field f = Sample.class.getDeclaredField("strField");
        Injector injector = Injector.create(f, "setStrField", "metaUnique");
        assertNotNull(injector);
        assertEquals(String.class, injector.getType());
        assertEquals("strField", injector.getName());
        assertEquals("setStrField", injector.getDisplayName());
        assertEquals("metaUnique", injector.getUniqueFieldName());
        assertEquals(f.getGenericType(), injector.getGenericType());
    }
}
