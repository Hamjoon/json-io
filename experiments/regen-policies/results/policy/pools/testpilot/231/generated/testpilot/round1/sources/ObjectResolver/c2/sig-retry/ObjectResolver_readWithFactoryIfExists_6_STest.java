package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.util.io.annotations.Factory;   // correct annotation package
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Type;

/**
 * Tests the protected {@code readWithFactoryIfExists} method of {@link ObjectResolver}.
 * The test creates an {@link ObjectResolver} using the public constructor that requires
 * the three mandatory collaborators (ReadOptions, ReferenceTracker, Converter) and
 * invokes the method via reflection.
 */
public class ObjectResolver_readWithFactoryIfExists_6_STest {

    // Class that defines a static factory method annotated with @Factory
    public static class WithFactory {
        private final int value;

        private WithFactory(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        @Factory
        public static WithFactory create(Map<String, Object> map) {
            // The map is expected to contain the key "value"
            return new WithFactory((Integer) map.get("value"));
        }
    }

    // Class that does NOT define a factory method
    public static class NoFactory {
        private final String data;

        public NoFactory(String data) {
            this.data = data;
        }

        public String getData() {
            return data;
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // Arrange – ObjectResolver instance (using the public constructor)
        ObjectResolver resolver = new ObjectResolver(new ReadOptions(),
                                                     new ReferenceTracker(),
                                                     new Converter());

        // ----------- Scenario 1: a factory method exists ----------
        Map<String, Object> map = new HashMap<>();
        map.put("value", 42);

        // Act – invoke the protected method via reflection (since it is protected)
        Object resultWithFactory = invokeReadWithFactoryIfExists(resolver, map, WithFactory.class);

        // Assert – the factory should have been used to create a WithFactory instance
        assertTrue("Result should be an instance of WithFactory", resultWithFactory instanceof WithFactory);
        assertEquals("Factory should have set the correct value", 42, ((WithFactory) resultWithFactory).getValue());

        // ----------- Scenario 2: no factory method, object should be returned unchanged ----------
        String original = "plain string";

        Object resultNoFactory = invokeReadWithFactoryIfExists(resolver, original, String.class);

        // Assert – the original object is returned unchanged
        assertSame("When no factory exists, the original object must be returned", original, resultNoFactory);
    }

    /**
     * Helper that uses reflection to call the protected {@code readWithFactoryIfExists}
     * method on {@link ObjectResolver}. This keeps the test focused on the method's
     * behaviour without needing to change its visibility.
     */
    private static Object invokeReadWithFactoryIfExists(ObjectResolver resolver, Object o, Type inferredType) {
        try {
            java.lang.reflect.Method method = ObjectResolver.class
                    .getDeclaredMethod("readWithFactoryIfExists", Object.class, Type.class);
            method.setAccessible(true);
            return method.invoke(resolver, o, inferredType);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke readWithFactoryIfExists", e);
        }
    }
}
