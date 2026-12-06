package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MethodInjectorFactory_createInjector_1_SBTest {

    // Simple class used only for obtaining a java.lang.reflect.Field instance.
    // It also provides the setter methods that the factory expects to find.
    private static class Dummy {
        public String myField;

        // non‑standard setter name used in the first part of the test
        public void customSetter(String value) {
            this.myField = value;
        }

        // standard Java‑bean setter name used in the second part of the test
        public void setMyField(String value) {
            this.myField = value;
        }
    }

    @Test
    public void testCreateInjector() throws Exception {
        // -----------------------------------------------------------------
        // 1️⃣  Test that a non‑standard name supplied in the map is used.
        // -----------------------------------------------------------------
        Field field = Dummy.class.getDeclaredField("myField");

        // Build the non‑standard name map: Dummy.myField -> "customSetter"
        Map<String, String> inner = new HashMap<>();
        inner.put("myField", "customSetter");
        Map<Class<?>, Map<String, String>> nonStandardNames = new HashMap<>();
        nonStandardNames.put(Dummy.class, inner);

        String uniqueName = "uid-123";

        MethodInjectorFactory factory = new MethodInjectorFactory();
        Injector injector = factory.createInjector(field, nonStandardNames, uniqueName);

        assertNotNull("Injector must not be null", injector);

        // The Injector class stores the method name in a private field.
        // The exact field name is not part of the public API, so we obtain it via reflection.
        String methodName = extractMethodName(injector);
        assertEquals("customSetter", methodName);
        assertEquals(uniqueName, extractUniqueName(injector));

        // -----------------------------------------------------------------
        // 2️⃣  Test that when no mapping exists the default setter name is used.
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();
        Injector defaultInjector = factory.createInjector(field, emptyMap, uniqueName);

        assertNotNull("Default injector must not be null", defaultInjector);
        String defaultMethodName = extractMethodName(defaultInjector);
        // Expected Java‑bean setter name for "myField" → "setMyField"
        assertEquals("setMyField", defaultMethodName);
        assertEquals(uniqueName, extractUniqueName(defaultInjector));
    }

    /**
     * Uses reflection to obtain the method name stored inside an {@link Injector}.
     * The internal field is called either "method" or "methodName" depending on the
     * library version. This helper tries both names.
     */
    private static String extractMethodName(Injector injector) throws Exception {
        Class<?> cls = injector.getClass();
        try {
            Field f = cls.getDeclaredField("method");
            f.setAccessible(true);
            return (String) f.get(injector);
        } catch (NoSuchFieldException ignored) {
            // try the alternative name
            Field f = cls.getDeclaredField("methodName");
            f.setAccessible(true);
            return (String) f.get(injector);
        }
    }

    /**
     * Uses reflection to obtain the unique name stored inside an {@link Injector}.
     * The internal field is called either "uniqueName" or "name" depending on the
     * library version.
     */
    private static String extractUniqueName(Injector injector) throws Exception {
        Class<?> cls = injector.getClass();
        try {
            Field f = cls.getDeclaredField("uniqueName");
            f.setAccessible(true);
            return (String) f.get(injector);
        } catch (NoSuchFieldException ignored) {
            Field f = cls.getDeclaredField("name");
            f.setAccessible(true);
            return (String) f.get(injector);
        }
    }
}
