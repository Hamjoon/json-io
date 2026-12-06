package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /* ----------------------------------------------------------------------
     * Helper test bean used for reflection in the tests.
     * ---------------------------------------------------------------------- */
    public static class TestBean {
        public int age;
        public String name;
        public String URL;          // field that already starts with upper‑case letters

        // custom getter for "age"
        public int retrieveAge() { return age; }

        // normal getter for "name"
        public String getName() { return name; }

        // custom getter for "URL"
        public String getURL() { return URL; }
    }

    private static Field getField(Class<?> clazz, String fieldName) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * 1. Test the public method buildAccessor() – default getter naming.
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildAccessor_DefaultGetter() {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = getField(TestBean.class, "name");               // field name = "name"
        Map<Class<?>, Map<String, String>> nonStandard = Collections.emptyMap();
        String uniqueName = "uniqueName";

        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueName);

        // The accessor should be a method accessor (not a field accessor)
        assertTrue("Accessor should represent a method", accessor.isMethod());

        // Expected getter name is "getName"
        assertEquals("Method name should be default getter", "getName", accessor.getFieldOrMethodName());

        // Unique field name should be preserved
        assertEquals("Unique field name should be propagated", uniqueName, accessor.getUniqueFieldName());

        // Declaring class should be TestBean
        assertEquals(TestBean.class, accessor.getDeclaringClass());
    }

    /* ----------------------------------------------------------------------
     * 2. Test buildAccessor() when a non‑standard getter is supplied via the map.
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildAccessor_CustomGetterFromMap() {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = getField(TestBean.class, "age");                // field name = "age"

        // Build a non‑standard getters map: TestBean -> { "age" -> "retrieveAge" }
        Map<String, String> beanMap = new HashMap<>();
        beanMap.put("age", "retrieveAge");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(TestBean.class, beanMap);

        String uniqueName = "ageField";

        Accessor accessor = factory.buildAccessor(field, nonStandard, uniqueName);

        assertTrue(accessor.isMethod());
        assertEquals("retrieveAge", accessor.getFieldOrMethodName());
        assertEquals(uniqueName, accessor.getUniqueFieldName());
        assertEquals(TestBean.class, accessor.getDeclaringClass());
    }

    /* ----------------------------------------------------------------------
     * 3. Test buildAccessor() with a null nonStandardGetters map (should fall back
     *    to the regular getter naming convention).
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildAccessor_NullNonStandardMap() {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = getField(TestBean.class, "URL");                // field name = "URL"

        Accessor accessor = factory.buildAccessor(field, null, null);

        assertTrue(accessor.isMethod());
        // For field "URL" the default getter is "getURL"
        assertEquals("getURL", accessor.getFieldOrMethodName());
        // Unique field name may be null – accessor should handle it gracefully
        assertNull(accessor.getUniqueFieldName());
    }

    /* ----------------------------------------------------------------------
     * 4. Test that passing a null Field results in a NullPointerException.
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testBuildAccessor_NullFieldThrows() {
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        factory.buildAccessor(null, Collections.emptyMap(), "any");
    }

    /* ----------------------------------------------------------------------
     * 5. Directly test the private static createGetterName() via reflection.
     *    Covers normal, single‑character, and already‑capitalised field names.
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateGetterName_VariousScenarios() throws Exception {
        Method createGetter = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        createGetter.setAccessible(true);

        // Normal lower‑case field name
        String result1 = (String) createGetter.invoke(null, "age");
        assertEquals("getAge", result1);

        // Single‑character field name
        String result2 = (String) createGetter.invoke(null, "x");
        assertEquals("getX", result2);

        // Field name already starts with an upper‑case letter
        String result3 = (String) createGetter.invoke(null, "URL");
        assertEquals("getURL", result3);
    }

    /* ----------------------------------------------------------------------
     * 6. Edge case: field name with leading underscore – ensure getter is still
     *    formed correctly (underscore is treated as a normal character).
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateGetterName_LeadingUnderscore() throws Exception {
        Method createGetter = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        createGetter.setAccessible(true);

        String result = (String) createGetter.invoke(null, "_value");
        // Expected: "get_Value"
        assertEquals("get_Value", result);
    }
}
