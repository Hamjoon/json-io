package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class MethodInjectorFactoryTest {

    /** Helper class used only for reflection – provides fields we can pass to the factory. */
    private static class Sample {
        public int count;
        public String name;
    }

    /**
     * Accesses the private static {@code createSetterName} method via reflection
     * and verifies that it builds a proper Java‑Bean setter name for a variety of
     * field names, including single‑character names and names that already start
     * with an upper‑case character.
     */
    @Test
    public void testCreateSetterName() throws Exception {
        // Obtain the private static method
        Method method = MethodInjectorFactory.class.getDeclaredMethod("createSetterName", String.class);
        method.setAccessible(true);

        // Normal lower‑case field name
        String result1 = (String) method.invoke(null, "value");
        assertEquals("setValue", result1);

        // Single‑character field name
        String result2 = (String) method.invoke(null, "x");
        assertEquals("setX", result2);

        // Field name that already starts with an upper‑case character (edge case)
        String result3 = (String) method.invoke(null, "URL");
        assertEquals("setURL", result3);
    }

    /**
     * Verifies that {@code createInjector} falls back to the default setter name
     * when no custom mapping is supplied.  The returned {@link Injector} should
     * contain the generated method name as its display name and preserve the
     * unique field name that was supplied.
     */
    @Test
    public void testCreateInjector_usesDefaultSetterWhenNoMapping() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Grab the field we will ask the factory to inject
        Field field = Sample.class.getDeclaredField("count");

        // No custom mappings at all
        Map<Class<?>, Map<String, String>> nonStandardNames = Collections.emptyMap();

        String uniqueName = "uniqueCount";

        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);
        assertNotNull("Injector must not be null", injector);

        // The display name (or name) should be the generated setter name
        String expectedSetter = "setCount";
        // The Injector API provides both getName() and getDisplayName(); we check both
        assertEquals("Injector display name should match generated setter", expectedSetter, injector.getDisplayName());
        assertEquals("Injector name should match generated setter", expectedSetter, injector.getName());

        // Unique field name must be propagated unchanged
        assertEquals("Unique field name must be preserved", uniqueName, injector.getUniqueFieldName());
    }

    /**
     * Verifies that {@code createInjector} honours a custom method name supplied
     * via the {@code nonStandardNames} map.  The map is keyed first by the
     * declaring class, then by the field name.
     */
    @Test
    public void testCreateInjector_usesMappingWhenProvided() throws Exception {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = Sample.class.getDeclaredField("name");

        // Build a mapping: Sample.class -> ("name" -> "customSetName")
        Map<String, String> fieldToMethod = new HashMap<>();
        fieldToMethod.put("name", "customSetName");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(Sample.class, fieldToMethod);

        String uniqueName = "uniqueName";

        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);
        assertNotNull("Injector must not be null", injector);

        // The injector should now expose the custom method name
        String expectedMethod = "customSetName";
        assertEquals("Injector display name should reflect custom mapping", expectedMethod, injector.getDisplayName());
        assertEquals("Injector name should reflect custom mapping", expectedMethod, injector.getName());

        // Unique field name must still be propagated unchanged
        assertEquals("Unique field name must be preserved", uniqueName, injector.getUniqueFieldName());
    }

    /**
     * Ensures that a {@code null} field argument results in a {@link NullPointerException}
     * (the implementation dereferences {@code field.getName()} immediately).
     */
    @Test(expected = NullPointerException.class)
    public void testCreateInjector_nullField_throwsNPE() {
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Map<Class<?>, Map<String, String>> nonStandardNames = Collections.emptyMap();
        factory.createInjector(null, nonStandardNames, "anyUniqueName");
    }

    /**
     * Demonstrates that the default {@code getMapping} method (inherited from
     * {@link InjectorFactory}) correctly returns an {@link Optional} when a
     * mapping exists and an empty {@link Optional} otherwise.
     */
    @Test
    public void testGetMappingDefaultImplementation() {
        // Use an anonymous subclass just to expose the default method
        InjectorFactory factory = new MethodInjectorFactory();

        // Prepare a map that contains a mapping for Sample.class / "count"
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("count", "mappedSetCount");
        Map<Class<?>, Map<String, String>> classMap = new HashMap<>();
        classMap.put(Sample.class, fieldMap);

        // Existing mapping
        Optional<String> present = factory.getMapping(classMap, Sample.class, "count");
        assertTrue("Mapping should be present", present.isPresent());
        assertEquals("mappedSetCount", present.get());

        // Missing mapping
        Optional<String> absent = factory.getMapping(classMap, Sample.class, "nonexistent");
        assertFalse("Mapping should be absent", absent.isPresent());
    }
}
