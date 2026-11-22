package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class GetMethodAccessorFactoryTest {

    /** Simple POJO used for testing accessor creation. */
    public static class Sample {
        private int value;
        private String name;

        public Sample(int value, String name) {
            this.value = value;
            this.name = name;
        }

        // Standard getter – should be discovered when no custom mapping exists
        public int getValue() {
            return value;
        }

        // Non‑standard getter – will be used when a custom mapping is supplied
        public String obtainName() {
            return name;
        }
    }

    /**
     * Helper that uses reflection to call the private static {@code createGetterName}
     * method of {@link GetMethodAccessorFactory}.  This allows us to verify the
     * naming convention without needing to expose the method publicly.
     */
    private static String invokeCreateGetterName(String fieldName) throws Exception {
        java.lang.reflect.Method m = GetMethodAccessorFactory.class
                .getDeclaredMethod("createGetterName", String.class);
        m.setAccessible(true);
        return (String) m.invoke(null, fieldName);
    }

    @Test
    public void testCreateGetterNameProducesCorrectMethodName() throws Exception {
        assertEquals("getFoo", invokeCreateGetterName("foo"));
        assertEquals("getX", invokeCreateGetterName("x"));
        assertEquals("getURL", invokeCreateGetterName("uRL")); // respects original case after first char
    }

    @Test
    public void testBuildAccessorUsesStandardGetterWhenNoCustomMapping() throws Exception {
        // Arrange
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = Sample.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>(); // empty map
        String uniqueFieldName = "value";

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert – the accessor should be a method accessor for the standard getter
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be the standard getter", "getValue", accessor.getFieldOrMethodName());
        assertEquals("Unique field name should be preserved", uniqueFieldName, accessor.getUniqueFieldName());

        // Retrieve the value via the accessor and verify it matches the underlying object
        Sample instance = new Sample(42, "ignored");
        Object retrieved = accessor.retrieve(instance);
        assertEquals("Accessor should retrieve the correct value via getValue()", 42, retrieved);
    }

    @Test
    public void testBuildAccessorUsesCustomGetterWhenMappingProvided() throws Exception {
        // Arrange
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = Sample.class.getDeclaredField("name");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        Map<String, String> classMap = new HashMap<>();
        classMap.put("name", "obtainName"); // custom getter name
        nonStandardGetters.put(Sample.class, classMap);
        String uniqueFieldName = "name";

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert – the accessor should use the custom method name
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be the custom getter from the map", "obtainName", accessor.getFieldOrMethodName());
        assertEquals("Unique field name should be preserved", uniqueFieldName, accessor.getUniqueFieldName());

        // Retrieve the value via the accessor and verify it matches the underlying object
        Sample instance = new Sample(0, "customName");
        Object retrieved = accessor.retrieve(instance);
        assertEquals("Accessor should retrieve the correct value via obtainName()", "customName", retrieved);
    }

    @Test
    public void testBuildAccessorFallsBackToStandardGetterWhenMappingDoesNotContainField() throws Exception {
        // Arrange
        GetMethodAccessorFactory factory = new GetMethodAccessorFactory();
        Field field = Sample.class.getDeclaredField("value");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        // Provide a map for the class, but without an entry for the field "value"
        Map<String, String> classMap = new HashMap<>();
        classMap.put("someOtherField", "irrelevantMethod");
        nonStandardGetters.put(Sample.class, classMap);
        String uniqueFieldName = "value";

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert – should revert to the conventional getter name
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Should fall back to standard getter name", "getValue", accessor.getFieldOrMethodName());

        // Verify retrieval works as expected
        Sample instance = new Sample(99, "ignored");
        Object retrieved = accessor.retrieve(instance);
        assertEquals(99, retrieved);
    }
}
