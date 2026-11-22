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

    // -----------------------------------------------------------------
    // Helper classes used only for reflection in the tests
    // -----------------------------------------------------------------
    private static class Sample {
        private String value;
        private int age;
        private String x;
        private String URL;
    }

    /**
     * Verify that when a non‑standard name mapping exists for a field,
     * {@link MethodInjectorFactory#createInjector(Field, Map, String)} uses the
     * mapped method name.
     */
    @Test
    public void testCreateInjectorUsesMappedMethodName() throws Exception {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = Sample.class.getDeclaredField("value");
        String uniqueName = "uniqueValue";

        // non‑standard mapping: Sample.class -> ("value" -> "customSetValue")
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customSetValue");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(Sample.class, fieldMap);

        // Act
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        // Assert
        assertNotNull("Injector must not be null", injector);
        // The Injector API exposes the display name – this is the method name
        // that the factory supplied to Injector.create(...).
        assertEquals("customSetValue", injector.getDisplayName());
        assertEquals(uniqueName, injector.getUniqueFieldName());
    }

    /**
     * Verify that when there is **no** mapping for the field, the factory
     * builds the conventional setter name (set + capitalised field name).
     */
    @Test
    public void testCreateInjectorUsesGeneratedSetterName() throws Exception {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();

        Field field = Sample.class.getDeclaredField("age");
        String uniqueName = "uniqueAge";

        // Empty mapping – no entry for Sample.class
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();

        // Act
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        // Assert
        assertNotNull(injector);
        // Expected generated setter: setAge
        assertEquals("setAge", injector.getDisplayName());
        assertEquals(uniqueName, injector.getUniqueFieldName());
    }

    /**
     * Verify that the generated setter name works correctly for a single‑character
     * field name.
     */
    @Test
    public void testCreateSetterNameSingleCharacterField() throws Exception {
        // Use reflection to call the private static method createSetterName
        java.lang.reflect.Method method = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, "x");
        assertEquals("setX", result);
    }

    /**
     * Verify that the generated setter name preserves an already‑uppercase first
     * character (e.g., field name "URL" becomes "setURL").
     */
    @Test
    public void testCreateSetterNameAllUppercaseField() throws Exception {
        java.lang.reflect.Method method = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        method.setAccessible(true);

        String result = (String) method.invoke(null, "URL");
        assertEquals("setURL", result);
    }

    /**
     * End‑to‑end test that the injector created by the factory can actually
     * inject a value into a target object using the generated setter.
     * This test does not rely on any mocking – it uses the real Injector API.
     */
    @Test
    public void testInjectorCanSetValueViaGeneratedSetter() throws Exception {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();

        // Use the field "value" (type String) from Sample
        Field field = Sample.class.getDeclaredField("value");
        String uniqueName = "uniqueValue";

        // No custom mapping – we expect the generated setter name "setValue"
        Injector injector = factory.createInjector(field, new HashMap<>(), uniqueName);

        // Prepare a Sample instance with a private field; the generated setter
        // will be invoked via MethodHandle inside the Injector.
        Sample target = new Sample();

        // Act – inject the string "hello"
        injector.inject(target, "hello");

        // Assert – the private field should now contain "hello"
        field.setAccessible(true);
        assertEquals("hello", field.get(target));
    }
}
