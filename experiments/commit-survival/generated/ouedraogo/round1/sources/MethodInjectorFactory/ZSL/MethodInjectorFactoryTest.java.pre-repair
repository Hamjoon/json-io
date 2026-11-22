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

    /**
     * Simple POJO used for injection tests.
     */
    public static class Sample {
        private String value;

        public void setValue(String value) {
            this.value = value;
        }

        // custom setter used for mapping test
        public void customSetter(String value) {
            this.value = "custom:" + value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Verify that when no custom mapping is supplied the factory builds an Injector that
     * calls the conventional JavaBean setter (i.e., set + capitalized field name).
     */
    @Test
    public void testCreateInjectorUsesDefaultSetter() throws Exception {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = Sample.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        String uniqueName = "uniqueField";

        // Act
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        // Assert
        // The injector should use the default setter name "setValue"
        assertEquals("setValue", injector.getName());
        assertEquals(uniqueName, injector.getUniqueFieldName());

        // Verify that the injector actually invokes the setter
        Sample sample = new Sample();
        injector.inject(sample, "testValue");
        assertEquals("testValue", sample.getValue());
    }

    /**
     * Verify that when a custom mapping is supplied the factory uses the mapped method name.
     */
    @Test
    public void testCreateInjectorUsesCustomMapping() throws Exception {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = Sample.class.getDeclaredField("value");

        // Build a mapping: Sample.class -> ("value" -> "customSetter")
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "customSetter");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(Sample.class, fieldMap);

        String uniqueName = "customUnique";

        // Act
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        // Assert
        // The injector should now use the custom method name "customSetter"
        assertEquals("customSetter", injector.getName());
        assertEquals(uniqueName, injector.getUniqueFieldName());

        // Verify that the injector invokes the custom setter correctly
        Sample sample = new Sample();
        injector.inject(sample, "hello");
        // customSetter prefixes the value with "custom:"
        assertEquals("custom:hello", sample.getValue());
    }

    /**
     * Verify that the unique field name supplied to the factory is stored in the Injector.
     */
    @Test
    public void testCreateInjectorUniqueNameStored() throws Exception {
        // Arrange
        MethodInjectorFactory factory = new MethodInjectorFactory();
        Field field = Sample.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();
        String uniqueName = "myUniqueName";

        // Act
        Injector injector = factory.createInjector(field, emptyMap, uniqueName);

        // Assert
        assertEquals(uniqueName, injector.getUniqueFieldName());
    }

    /**
     * Directly test the private static createSetterName utility via reflection.
     */
    @Test
    public void testCreateSetterNameUtility() throws Exception {
        // Access the private static method
        java.lang.reflect.Method method = MethodInjectorFactory.class
                .getDeclaredMethod("createSetterName", String.class);
        method.setAccessible(true);

        // Various field name scenarios
        assertEquals("setX", method.invoke(null, "x"));
        assertEquals("setAbc", method.invoke(null, "abc"));
        assertEquals("setA", method.invoke(null, "a"));
        assertEquals("setValue", method.invoke(null, "value"));
    }

    /**
     * Verify that the default getMapping implementation correctly returns an empty Optional
     * when no mapping exists for the given class/field.
     */
    @Test
    public void testGetMappingReturnsEmptyWhenAbsent() {
        // Arrange
        InjectorFactory factory = new MethodInjectorFactory(); // uses default getMapping
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        // Act
        Optional<String> result = factory.getMapping(emptyMap, Sample.class, "nonexistent");

        // Assert
        assertFalse(result.isPresent());
    }

    /**
     * Verify that the default getMapping implementation returns the mapped value when present.
     */
    @Test
    public void testGetMappingReturnsValueWhenPresent() {
        // Arrange
        InjectorFactory factory = new MethodInjectorFactory();
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("value", "mappedSetter");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(Sample.class, fieldMap);

        // Act
        Optional<String> result = factory.getMapping(map, Sample.class, "value");

        // Assert
        assertTrue(result.isPresent());
        assertEquals("mappedSetter", result.get());
    }
}
