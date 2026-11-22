package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /* -----------------------------------------------------------
     * Helper classes used for reflection tests
     * ----------------------------------------------------------- */
    static class SampleBean {
        private String name;
        private int id;
        private String URL;          // field that already starts with an upper‑case letter

        // non‑standard getter for “name”
        public String customName() { return name; }
    }

    /* -----------------------------------------------------------
     * Tests for the private static createGetterName method
     * ----------------------------------------------------------- */
    @Test
    public void testCreateGetterNameSimple() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "value");
        assertEquals("getValue", result);
    }

    @Test
    public void testCreateGetterNameSingleCharacter() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "x");
        assertEquals("getX", result);
    }

    @Test
    public void testCreateGetterNameAlreadyUpperCase() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        String result = (String) m.invoke(null, "URL");
        assertEquals("getURL", result);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateGetterNameEmptyStringThrows() throws Exception {
        Method m = GetMethodAccessorFactory.class.getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        m.invoke(null, "");   // should throw because charAt(0) is illegal
    }

    /* -----------------------------------------------------------
     * Tests for the default getPossibleMethodName implementation
     * ----------------------------------------------------------- */
    @Test
    public void testGetPossibleMethodNameFound() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        Map<String, String> inner = new HashMap<>();
        inner.put("name", "customName");
        map.put(SampleBean.class, inner);

        String possible = factory.getPossibleMethodName(map, SampleBean.class, "name");
        assertEquals("customName", possible);
    }

    @Test
    public void testGetPossibleMethodNameNotFound() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        Map<Class<?>, Map<String, String>> map = new HashMap<>(); // empty map

        String possible = factory.getPossibleMethodName(map, SampleBean.class, "id");
        assertNull(possible);
    }

    /* -----------------------------------------------------------
     * Tests for buildAccessor – standard getter generation
     * ----------------------------------------------------------- */
    @Test
    public void testBuildAccessorStandardGetter() throws Exception {
        Field field = SampleBean.class.getDeclaredField("id"); // field name “id”
        AccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, null, "uniqueId");

        // Expect default getter name “getId”
        assertTrue(accessor.isMethod());
        assertEquals("getId", accessor.getFieldOrMethodName());
        assertEquals("uniqueId", accessor.getUniqueFieldName());
        // The accessor should be able to retrieve the value via reflection
        SampleBean bean = new SampleBean();
        Method setId = SampleBean.class.getDeclaredMethod("setId", int.class);
        // there is no setId method, so set via reflection directly
        field.setAccessible(true);
        field.setInt(bean, 42);
        assertEquals(42, accessor.retrieve(bean));
    }

    @Test
    public void testBuildAccessorStandardGetterSingleCharField() throws Exception {
        Field field = SampleBean.class.getDeclaredField("id"); // reuse, but test name generation
        AccessorFactory factory = new GetMethodAccessorFactory();

        // Simulate a field named “x” on a temporary class
        class Temp { private int x; }
        Field xField = Temp.class.getDeclaredField("x");

        Accessor accessor = factory.buildAccessor(xField, null, "uniqueX");
        assertTrue(accessor.isMethod());
        assertEquals("getX", accessor.getFieldOrMethodName());
        assertEquals("uniqueX", accessor.getUniqueFieldName());
    }

    @Test
    public void testBuildAccessorStandardGetterFieldAlreadyUpperCase() throws Exception {
        Field field = SampleBean.class.getDeclaredField("URL"); // field name “URL”
        AccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, null, "uniqueURL");
        assertTrue(accessor.isMethod());
        assertEquals("getURL", accessor.getFieldOrMethodName());
        assertEquals("uniqueURL", accessor.getUniqueFieldName());
    }

    /* -----------------------------------------------------------
     * Tests for buildAccessor – non‑standard getter handling
     * ----------------------------------------------------------- */
    @Test
    public void testBuildAccessorUsesNonStandardGetter() throws Exception {
        Field field = SampleBean.class.getDeclaredField("name");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        Map<String, String> inner = new HashMap<>();
        inner.put("name", "customName"); // map field “name” to method “customName”
        map.put(SampleBean.class, inner);

        AccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, map, "uniqueName");

        // The accessor must be created for the method name supplied by the map
        assertTrue(accessor.isMethod());
        assertEquals("customName", accessor.getFieldOrMethodName());
        assertEquals("uniqueName", accessor.getUniqueFieldName());

        // Verify that the method actually returns the field value
        SampleBean bean = new SampleBean();
        // Set the private field via reflection
        field.setAccessible(true);
        field.set(bean, "hello");
        assertEquals("hello", accessor.retrieve(bean));
    }

    @Test
    public void testBuildAccessorWithNullNonStandardMapFallsBackToStandard() throws Exception {
        Field field = SampleBean.class.getDeclaredField("name");
        AccessorFactory factory = new GetMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, null, "uniqueName");

        // Should fall back to the conventional getter “getName”
        assertTrue(accessor.isMethod());
        assertEquals("getName", accessor.getFieldOrMethodName());
        assertEquals("uniqueName", accessor.getUniqueFieldName());
    }

    /* -----------------------------------------------------------
     * Defensive test – ensure that passing a null Field throws NPE
     * ----------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testBuildAccessorNullFieldThrows() {
        AccessorFactory factory = new GetMethodAccessorFactory();
        factory.buildAccessor(null, null, "any");
    }
}
