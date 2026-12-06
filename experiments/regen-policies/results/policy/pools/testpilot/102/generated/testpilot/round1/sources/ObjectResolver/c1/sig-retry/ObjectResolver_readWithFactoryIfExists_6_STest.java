package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_readWithFactoryIfExists_6_STest {

    // -----------------------------------------------------------------
    // Helper classes used by the test
    // -----------------------------------------------------------------
    public static class NoFactoryClass {
        public String data;
    }

    public static class WithFactoryClass {
        public String value;

        private WithFactoryClass(String v) {
            this.value = v;
        }

        /**
         * Json‑io looks for a static method named “factory” (or annotated with @Factory)
         * that takes a Map and returns an instance of the target type.
         */
        public static WithFactoryClass factory(Map<String, Object> map) {
            return new WithFactoryClass((String) map.get("value"));
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // Arrange – create the resolver that will be exercised.
        // ObjectResolver has a no‑arg constructor that creates its own Injector,
        // so we can use it directly without constructing an Injector ourselves.
        ObjectResolver resolver = new ObjectResolver();

        // -----------------------------------------------------------------
        // 1) When a factory method exists the map should be transformed
        // -----------------------------------------------------------------
        Map<String, Object> sourceMap = new HashMap<>();
        sourceMap.put("value", "factory‑produced");

        // Act
        Object result = resolver.readWithFactoryIfExists(sourceMap, (Type) WithFactoryClass.class);

        // Assert
        assertTrue("Result should be an instance created by the factory", result instanceof WithFactoryClass);
        assertEquals("factory‑produced", ((WithFactoryClass) result).value);
        // The original map must not be returned
        assertNotSame("Factory should not return the original map", sourceMap, result);

        // -----------------------------------------------------------------
        // 2) When no factory method exists the original object is returned unchanged
        // -----------------------------------------------------------------
        Map<String, Object> plainMap = new HashMap<>();
        plainMap.put("data", "unchanged");

        Object unchanged = resolver.readWithFactoryIfExists(plainMap, (Type) NoFactoryClass.class);

        // Assert
        assertSame("When no factory exists the original object must be returned", plainMap, unchanged);
    }
}
