package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SBDTest {

    // simple class used only for reflection in the test
    private static class TestClass {
        private String myValue;

        // default JavaBean setter – used when no custom mapping is supplied
        public void setMyValue(String myValue) {
            this.myValue = myValue;
        }

        // custom setter – used when a custom mapping is supplied
        public void customSetter(String myValue) {
            this.myValue = myValue;
        }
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
        Map<String, String> nonStandardNames = new HashMap<>();
        nonStandardNames.put("myValue", "customSetter");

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
        // The concrete injector stores the java.lang.reflect.Method in a private field called "method"
        Field methodField = injector.getClass().getDeclaredField("method");
        methodField.setAccessible(true);
        Object methodObj = methodField.get(injector);
        if (methodObj instanceof Method) {
            return ((Method) methodObj).getName();
        }
        // Fallback – should never happen with the current implementation
        return methodObj != null ? methodObj.toString() : null;
    }

    private static String getUniqueName(Injector injector) throws Exception {
        // The concrete injector stores the unique name in a private field called "uniqueName"
        Field uniqueField = injector.getClass().getDeclaredField("uniqueName");
        uniqueField.setAccessible(true);
        return (String) uniqueField.get(injector);
    }
}
