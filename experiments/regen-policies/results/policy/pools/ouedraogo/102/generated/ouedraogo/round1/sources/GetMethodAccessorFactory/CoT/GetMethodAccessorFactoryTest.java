package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /* -----------------------------------------------------------------------
     * Helper classes used for reflection in the tests
     * ----------------------------------------------------------------------- */
    @SuppressWarnings("unused")
    private static class Sample {
        private int value;
        private String name;
        private String URL;               // field that already starts with a capital letter

        public int getValue() { return value; }
        public String getName() { return name; }
        public String getURL() { return URL; }

        // non‑standard getter for 'value'
        public int fetchValue() { return value; }
    }

    /**
     * 1. List of public methods (including default methods from the interface)
     *
     *   - Accessor buildAccessor(Field field,
     *                           Map<Class<?>, Map<String,String>> nonStandardGetters,
     *                           String uniqueFieldName)
     *
     *   - String getPossibleMethodName(Map<Class<?>, Map<String,String>> nonStandardGetters,
     *                                 Class<?> clazz,
     *                                 String fieldName)          // default method from AccessorFactory
     *
     *   (private static String createGetterName(String fieldName) is NOT public and therefore
     *    is exercised indirectly via reflection in a dedicated test.)
     */

    /* -----------------------------------------------------------------------
     * Basic functionality tests for buildAccessor(...)
     * ----------------------------------------------------------------------- */

    @Test
    public void testBuildAccessorUsesStandardGetter() throws Exception {
        Field field = Sample.class.getDeclaredField("name");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                Collections.emptyMap(),
                "uniqueName");

        // The accessor should be a method accessor for the conventional getter "getName"
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("getName", accessor.getFieldOrMethodName());
        assertEquals("uniqueName", accessor.getUniqueFieldName());
    }

    @Test
    public void testBuildAccessorUsesCustomGetterFromMap() throws Exception {
        Field field = Sample.class.getDeclaredField("value");
        Map<String, String> classMap = new HashMap<>();
        classMap.put("value", "fetchValue");               // non‑standard getter
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(Sample.class, classMap);

        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field,
                nonStandardGetters,
                "customUnique");

        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("fetchValue", accessor.getFieldOrMethodName());
        assertEquals("customUnique", accessor.getUniqueFieldName());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildAccessorNullFieldThrowsNPE() {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        factory.buildAccessor(null, Collections.emptyMap(), "any");
    }

    /* -----------------------------------------------------------------------
     * Tests for the default method getPossibleMethodName(...) provided by the
     * AccessorFactory interface.
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetPossibleMethodNameReturnsCustomName() {
        // arrange
        Field field;
        try {
            field = Sample.class.getDeclaredField("value");
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }

        Map<String, String> classMap = new HashMap<>();
        classMap.put("value", "fetchValue");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(Sample.class, classMap);

        AccessorFactory factory = new GetMethodAccessorFactory();

        // act
        String possible = factory.getPossibleMethodName(nonStandardGetters,
                Sample.class,
                field.getName());

        // assert
        assertEquals("fetchValue", possible);
    }

    @Test
    public void testGetPossibleMethodNameReturnsNullWhenNoCustomMapping() {
        Field field;
        try {
            field = Sample.class.getDeclaredField("name");
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }

        AccessorFactory factory = new GetMethodAccessorFactory();

        String possible = factory.getPossibleMethodName(Collections.emptyMap(),
                Sample.class,
                field.getName());

        assertNull(possible);
    }

    /* -----------------------------------------------------------------------
     * Edge‑case tests for the private static createGetterName(String) method.
     * We reach the method via reflection because it is private.
     * ----------------------------------------------------------------------- */

    @Test
    public void testCreateGetterNameSingleCharacterField() throws Exception {
        // field name "x" -> expected getter "getX"
        java.lang.reflect.Method m = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "x");
        assertEquals("getX", result);
    }

    @Test
    public void testCreateGetterNameAlreadyCapitalizedField() throws Exception {
        // field name "URL" -> expected getter "getURL"
        java.lang.reflect.Method m = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "URL");
        assertEquals("getURL", result);
    }

    @Test
    public void testCreateGetterNameComplexFieldName() throws Exception {
        // field name "myField" -> expected getter "getMyField"
        java.lang.reflect.Method m = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "myField");
        assertEquals("getMyField", result);
    }

    /* -----------------------------------------------------------------------
     * Additional sanity check: ensure that the accessor returned by
     * buildAccessor can actually retrieve a value via the underlying method.
     * ----------------------------------------------------------------------- */

    @Test
    public void testAccessorRetrieveInvokesMethodCorrectly() throws Exception {
        Sample instance = new Sample();
        // set private fields via reflection
        Field nameField = Sample.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(instance, "testName");

        Field nameAccessorField = Sample.class.getDeclaredField("name");
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(nameAccessorField,
                Collections.emptyMap(),
                "nameUnique");

        Object retrieved = accessor.retrieve(instance);
        assertEquals("testName", retrieved);
    }
}
