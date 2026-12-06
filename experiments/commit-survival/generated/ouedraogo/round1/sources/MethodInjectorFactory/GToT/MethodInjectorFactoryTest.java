package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only for the tests
     *  --------------------------------------------------------------------- */
    private static class SimpleBean {
        private String value;

        public void setValue(String value) {
            this.value = value;
        }
    }

    private static class BeanWithCustomSetter {
        private String value;

        public void customSetValue(String value) {
            this.value = value;
        }
    }

    private static class UpperCaseFieldBean {
        private String URL;   // field name already starts with an upper‑case letter

        public void setURL(String URL) {
            this.URL = URL;
        }
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods in MethodInjectorFactory
     *
     *  - Injector createInjector(Field field,
     *                            Map<Class<?>, Map<String, String>> nonStandardNames,
     *                            String uniqueName)
     *
     *  (The class also inherits the default method
     *   Optional<String> getMapping(Map<Class<?>, Map<String, String>> classToMapping,
     *                               Class<?> c,
     *                               String fieldName) from InjectorFactory,
     *   but it is not declared directly in this class.)
     *  --------------------------------------------------------------------- */

    /** -----------------------------------------------------------------------
     *  2. Basic test for the default behaviour (no non‑standard mapping)
     *  --------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_usesDefaultSetterName() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = SimpleBean.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Injector injector = factory.createInjector(field, emptyMap, "uniqueId");

        // The default setter name for field “value” is “setValue”.
        assertNotNull("Injector must not be null", injector);
        assertEquals("Expected default setter name to be used",
                "setValue", injector.getName());
        assertEquals("Unique field name must be propagated",
                "uniqueId", injector.getUniqueFieldName());
    }

    /** -----------------------------------------------------------------------
     *  3. Test that a non‑standard mapping overrides the default setter name
     *  --------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_usesNonStandardMapping() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = BeanWithCustomSetter.class.getDeclaredField("value");

        // Build a mapping that tells the factory to use “customSetValue” instead of “setValue”.
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customSetValue");
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        nonStandard.put(BeanWithCustomSetter.class, fieldMap);

        Injector injector = factory.createInjector(field, nonStandard, "uid2");

        assertNotNull("Injector must not be null", injector);
        assertEquals("Injector should use the method name from the mapping",
                "customSetValue", injector.getName());
        assertEquals("Unique field name must be propagated",
                "uid2", injector.getUniqueFieldName());
    }

    /** -----------------------------------------------------------------------
     *  4. Edge case – field name that already starts with an upper‑case letter
     *  --------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_FieldNameStartsWithUpperCase() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = UpperCaseFieldBean.class.getDeclaredField("URL");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Injector injector = factory.createInjector(field, emptyMap, "uid3");

        assertNotNull(injector);
        // Expected name: "setURL" (the first character is already upper‑case, so it stays the same)
        assertEquals("setURL", injector.getName());
    }

    /** -----------------------------------------------------------------------
     *  5. Verify the private static helper createSetterName works for typical cases
     *  --------------------------------------------------------------------- */
    @Test
    public void testCreateSetterName_usesReflectionToAccessPrivateMethod() throws Exception {
        // Use reflection to make the private static method accessible
        java.lang.reflect.Method method = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        method.setAccessible(true);

        // Normal lower‑case field name
        String result1 = (String) method.invoke(null, "myField");
        assertEquals("setMyField", result1);

        // Single‑character field name
        String result2 = (String) method.invoke(null, "x");
        assertEquals("setX", result2);

        // Field name already capitalised
        String result3 = (String) method.invoke(null, "URL");
        assertEquals("setURL", result3);
    }

    /** -----------------------------------------------------------------------
     *  6. Edge case – null Field argument (should throw NPE)
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testCreateInjector_NullFieldThrowsException() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        factory.createInjector(null, new HashMap<>(), "any");
    }

    /** -----------------------------------------------------------------------
     *  7. Edge case – null map argument (should throw NPE because the default
     *     getMapping implementation expects a non‑null map)
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testCreateInjector_NullMapThrowsException() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = SimpleBean.class.getDeclaredField("value");
        factory.createInjector(field, null, "any");
    }

    /** -----------------------------------------------------------------------
     *  8. Edge case – null uniqueName (the Injector API permits a null unique name,
     *     we verify that the factory forwards it unchanged)
     *  --------------------------------------------------------------------- */
    @Test
    public void testCreateInjector_NullUniqueNameIsAccepted() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = SimpleBean.class.getDeclaredField("value");
        Injector injector = factory.createInjector(field, new HashMap<>(), null);

        assertNotNull("Injector must be created even when uniqueName is null", injector);
        assertNull("Injector.getUniqueFieldName() should return null when a null uniqueName is supplied",
                injector.getUniqueFieldName());
    }

    /** -----------------------------------------------------------------------
     *  9. Verify that the default method getMapping (inherited from the interface)
     *     works correctly for present and absent entries.
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetMapping_DefaultImplementation() {
        // The factory does not override getMapping, so we can call it directly.
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("alpha", "setAlpha");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(SimpleBean.class, fieldMap);

        // Existing mapping
        Optional<String> present = factory.getMapping(map, SimpleBean.class, "alpha");
        assertTrue(present.isPresent());
        assertEquals("setAlpha", present.get());

        // Missing field mapping
        Optional<String> missingField = factory.getMapping(map, SimpleBean.class, "beta");
        assertFalse(missingField.isPresent());

        // Missing class mapping
        Optional<String> missingClass = factory.getMapping(map, BeanWithCustomSetter.class, "value");
        assertFalse(missingClass.isPresent());
    }
}
