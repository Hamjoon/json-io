package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SBDTest {

    // simple class used only for reflection in the test
    private static class TestClass {
        private String myValue;
    }

    /**
     * Verifies that {@link MethodInjectorFactory#createInjector(java.lang.reflect.Field, java.util.Map, String)}
     * respects a custom method name mapping when present and falls back to the conventional
     * JavaBean setter name when no mapping exists.
     */
    @Test
    public void testCreateInjector() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the field to be injected
        // -----------------------------------------------------------------
        Field field = TestClass.class.getDeclaredField("myValue");

        // -----------------------------------------------------------------
        // 2. Scenario A – custom method name supplied via nonStandardNames
        // -----------------------------------------------------------------
        Map<String, String> fieldMap = new HashMap<>();
        fieldMap.put("myValue", "customSetter");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(TestClass.class, fieldMap);

        MethodInjectorFactory factory = new MethodInjectorFactory();
        Injector customInjector = factory.createInjector(field, nonStandardNames, "uid-custom");

        assertNotNull("Injector should not be null when a custom mapping is supplied", customInjector);
        assertEquals("customSetter", getMethodName(customInjector));
        assertEquals("uid-custom", getUniqueName(customInjector));

        // -----------------------------------------------------------------
        // 3. Scenario B – no custom mapping, expect default setter name
        // -----------------------------------------------------------------
        Injector defaultInjector = factory.createInjector(field, Collections.emptyMap(), "uid-default");

        assertNotNull("Injector should not be null when no custom mapping is supplied", defaultInjector);
        // default JavaBean setter for field "myValue" is "setMyValue"
        assertEquals("setMyValue", getMethodName(defaultInjector));
        assertEquals("uid-default", getUniqueName(defaultInjector));
    }

    // -----------------------------------------------------------------
    // Helper methods – use reflection to read the private state of Injector
    // -----------------------------------------------------------------
    private static String getMethodName(Injector injector) throws Exception {
        // Injector stores the method name in a private field called "method"
        // (the actual name may differ; adjust if the library changes)
        Field methodField = injector.getClass().getDeclaredField("method");
        methodField.setAccessible(true);
        return (String) methodField.get(injector);
    }

    private static String getUniqueName(Injector injector) throws Exception {
        // Injector stores the unique name in a private field called "uniqueName"
        Field uniqueField = injector.getClass().getDeclaredField("uniqueName");
        uniqueField.setAccessible(true);
        return (String) uniqueField.get(injector);
    }
}
