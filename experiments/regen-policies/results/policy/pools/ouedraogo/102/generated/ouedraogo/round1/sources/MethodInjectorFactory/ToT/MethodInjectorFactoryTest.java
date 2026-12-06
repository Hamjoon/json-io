package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /* -------------------------------------------------------------
     * Helper classes used only for reflection in the tests
     * ------------------------------------------------------------- */
    public static class SimpleBean {
        public String name;
        public int age;
        public String URL;          // field that starts with an upper‑case letter
    }

    public static class BeanWithCustomMethod {
        public String customField;
    }

    /* -------------------------------------------------------------
     * Utility to obtain a Field instance; wraps the checked exception.
     * ------------------------------------------------------------- */
    private static Field getField(Class<?> clazz, String fieldName) {
        try {
            return clazz.getDeclaredField(fieldName);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------------------
     * 1. Default setter name generation (no custom mapping supplied)
     * ------------------------------------------------------------- */
    @Test
    public void testCreateInjector_UsesDefaultSetterWhenNoMapping() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = getField(SimpleBean.class, "name");

        // pass an empty map – no custom mapping exists
        Injector injector = factory.createInjector(field, Collections.emptyMap(), "uniqueId-1");

        // Expected default setter name is "setName"
        assertEquals("setName", injector.getDisplayName());
        assertEquals("uniqueId-1", injector.getUniqueFieldName());
    }

    /* -------------------------------------------------------------
     * 2. Custom method name supplied via nonStandardNames map
     * ------------------------------------------------------------- */
    @Test
    public void testCreateInjector_UsesCustomMappingWhenPresent() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = getField(BeanWithCustomMethod.class, "customField");

        // Build the non‑standard mapping: BeanWithCustomMethod → ("customField" → "mySpecialSetter")
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("customField", "mySpecialSetter");
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(BeanWithCustomMethod.class, fieldMap);

        Injector injector = factory.createInjector(field, classMap, "uniqueId-2");

        // The injector should now refer to the custom method name
        assertEquals("mySpecialSetter", injector.getDisplayName());
        assertEquals("uniqueId-2", injector.getUniqueFieldName());
    }

    /* -------------------------------------------------------------
     * 3. Empty nonStandardNames map – should fall back to default setter
     * ------------------------------------------------------------- */
    @Test
    public void testCreateInjector_EmptyMappingFallsBackToDefault() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = getField(SimpleBean.class, "age");

        Injector injector = factory.createInjector(field, Collections.emptyMap(), "uniqueId-3");

        // Default setter for "age" is "setAge"
        assertEquals("setAge", injector.getDisplayName());
        assertEquals("uniqueId-3", injector.getUniqueFieldName());
    }

    /* -------------------------------------------------------------
     * 4. Null nonStandardNames argument – method must handle it gracefully
     * ------------------------------------------------------------- */
    @Test
    public void testCreateInjector_NullMappingFallsBackToDefault() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = getField(SimpleBean.class, "age");

        // Pass null for the mapping argument
        Injector injector = factory.createInjector(field, null, "uniqueId-4");

        // Still expect default setter name
        assertEquals("setAge", injector.getDisplayName());
        assertEquals("uniqueId-4", injector.getUniqueFieldName());
    }

    /* -------------------------------------------------------------
     * 5. Field name that already starts with an uppercase character
     * ------------------------------------------------------------- */
    @Test
    public void testCreateInjector_FieldNameStartsWithUpperCase() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = getField(SimpleBean.class, "URL");

        Injector injector = factory.createInjector(field, Collections.emptyMap(), "uniqueId-5");

        // Expected: "setURL" – the first character is already uppercase, so it is kept as‑is
        assertEquals("setURL", injector.getDisplayName());
        assertEquals("uniqueId-5", injector.getUniqueFieldName());
    }

    /* -------------------------------------------------------------
     * 6. Null Field argument – should throw a NullPointerException
     * ------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testCreateInjector_NullFieldThrowsNPE() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        // Pass a null field; the implementation dereferences field.getName() → NPE
        factory.createInjector(null, Collections.emptyMap(), "anyId");
    }

    /* -------------------------------------------------------------
     * 7. Verify that the Injector produced can actually inject a value
     *    (basic functional sanity check)
     * ------------------------------------------------------------- */
    @Test
    public void testInjector_InjectsValueSuccessfully() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        SimpleBean bean = new SimpleBean();

        Field field = getField(SimpleBean.class, "name");
        Injector injector = factory.createInjector(field, Collections.emptyMap(), "injector-1");

        // Use the injector to set the value
        injector.inject(bean, "John Doe");

        // Verify that the underlying field was set
        assertEquals("John Doe", bean.name);
    }

    /* -------------------------------------------------------------
     * 8. Verify that the injector respects the unique field name
     *    (the unique name is stored and retrievable)
     * ------------------------------------------------------------- */
    @Test
    public void testInjector_UniqueFieldNameIsPreserved() {
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = getField(SimpleBean.class, "age");

        String unique = "myUniqueField-XYZ";
        Injector injector = factory.createInjector(field, Collections.emptyMap(), unique);

        assertEquals(unique, injector.getUniqueFieldName());
    }
}
