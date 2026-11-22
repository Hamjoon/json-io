package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /** -----------------------------------------------------------------------
     *  Helper class used to obtain {@link Field} instances for the tests.
     *  -------------------------------------------------------------------- */
    private static class Sample {
        public String name;
        private int age;
        public String URL;          // field that already starts with an upper‑case letter
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods in {@link MethodInjectorFactory}
     *  --------------------------------------------------------------------
     *  - Injector createInjector(Field field,
     *                           Map<Class<?>, Map<String, String>> nonStandardNames,
     *                           String uniqueName)
     *  - Optional<String> getMapping(Map<Class<?>, Map<String, String>> classToMapping,
     *                               Class<?> c,
     *                               String fieldName)   // default method from InjectorFactory
     *  -------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  2. Basic test – createInjector without any non‑standard mapping.
     *  The factory must build the default setter name ("set" + capitalised field name)
     *  and forward it to {@link Injector#create(Field,String,String)}.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_UsesDefaultSetterName() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = Sample.class.getField("name"); // public String name;
        Map<Class<?>, Map<String, String>> emptyMap = Collections.emptyMap();
        String uniqueName = "unique-1";

        Injector injector = factory.createInjector(field, emptyMap, uniqueName);

        assertNotNull("Injector should not be null", injector);
        assertEquals("Unique field name must be preserved", uniqueName, injector.getUniqueFieldName());

        // The default setter for field 'name' is 'setName'.  Most implementations expose the
        // method name via getName() or getDisplayName().  We assert against both, allowing
        // either to hold the expected value.
        String expectedMethod = "setName";
        boolean matches = expectedMethod.equals(injector.getName())
                       || expectedMethod.equals(injector.getDisplayName());
        assertTrue("Injector should refer to the default setter method '" + expectedMethod + "'", matches);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge case – a non‑standard mapping is supplied.
     *  The factory must pick the supplied method name instead of generating one.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_UsesNonStandardMapping() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = Sample.class.getField("name"); // public String name;

        // Build a mapping: Sample.class -> ("name" -> "customSetName")
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("name", "customSetName");
        Map<Class<?>, Map<String, String>> mapping = new HashMap<>();
        mapping.put(Sample.class, fieldMap);

        String uniqueName = "unique-2";

        Injector injector = factory.createInjector(field, mapping, uniqueName);

        assertNotNull("Injector should not be null", injector);
        assertEquals("Unique field name must be preserved", uniqueName, injector.getUniqueFieldName());

        // Verify that the injector refers to the custom method name.
        String expectedMethod = "customSetName";
        boolean matches = expectedMethod.equals(injector.getName())
                       || expectedMethod.equals(injector.getDisplayName());
        assertTrue("Injector should refer to the custom method name '" + expectedMethod + "'", matches);
    }

    /** -----------------------------------------------------------------------
     *  4. Verify the default method {@code getMapping} works as documented.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetMapping_FoundAndNotFound() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Prepare a mapping that contains an entry for Sample.age
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("age", "setAgeCustom");
        Map<Class<?>, Map<String, String>> mapping = new HashMap<>();
        mapping.put(Sample.class, fieldMap);

        // ---- Found case -------------------------------------------------------
        Optional<String> found = factory.getMapping(mapping, Sample.class, "age");
        assertTrue("Mapping should be present for 'age'", found.isPresent());
        assertEquals("setAgeCustom", found.get());

        // ---- Not‑found case ---------------------------------------------------
        Optional<String> notFound = factory.getMapping(mapping, Sample.class, "name");
        assertFalse("Mapping should be empty for a field without an entry", notFound.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  5. Edge case – {@code getMapping} with an empty outer map.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetMapping_EmptyOuterMap() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<Class<?>, Map<String, String>> emptyOuter = Collections.emptyMap();

        Optional<String> result = factory.getMapping(emptyOuter, Sample.class, "anyField");
        assertFalse("Result should be empty when the outer map is empty", result.isPresent());
    }

    /** -----------------------------------------------------------------------
     *  6. Edge case – {@code createInjector} receives a {@code null} Field.
     *  The implementation dereferences {@code field.getName()}, therefore a
     *  {@link NullPointerException} is expected.
     *  -------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testCreateInjector_NullField_ThrowsNPE() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        factory.createInjector(null, Collections.emptyMap(), "anyUniqueName");
    }

    /** -----------------------------------------------------------------------
     *  7. Private helper – test the private static method {@code createSetterName}
     *  via reflection.  This method is the core of the default naming convention.
     *  -------------------------------------------------------------------- */
    @Test
    public void testCreateSetterName_Reflection() throws Exception {
        // Access the private static method
        java.lang.reflect.Method m = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        m.setAccessible(true);

        // Normal lower‑case field name
        String result1 = (String) m.invoke(null, "value");
        assertEquals("setValue", result1);

        // Field name that already starts with an upper‑case character
        String result2 = (String) m.invoke(null, "URL");
        assertEquals("setU" + "RL", result2); // "setURL" -> "setU" + "RL"
        // The expected value is "setURL"
        assertEquals("setURL", result2);
    }
}
