package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactoryTest {

    /**
     * Helper class containing fields of various types and the corresponding
     * boolean “is” accessor methods that {@link IsMethodAccessorFactory} expects.
     */
    public static class Sample {
        private boolean active;
        private Boolean enabled;
        private int count;

        public Sample(boolean active, Boolean enabled, int count) {
            this.active = active;
            this.enabled = enabled;
            this.count = count;
        }

        // Expected "is" accessor methods for the boolean fields
        public boolean isActive() {
            return active;
        }

        public Boolean isEnabled() {
            return enabled;
        }

        // No isCount() method – count is not a boolean field
    }

    private final IsMethodAccessorFactory factory = new IsMethodAccessorFactory();
    private final Map<Class<?>, Map<String, String>> EMPTY_NON_STANDARD_GETTERS = Collections.emptyMap();

    @Test
    public void testCreateIsNameSimple() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
    }

    @Test
    public void testCreateIsNameSingleCharacterField() {
        // Edge case: field name consists of a single character
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
    }

    @Test
    public void testBuildAccessorReturnsNullForNonBooleanField() throws NoSuchFieldException {
        Field countField = Sample.class.getDeclaredField("count");
        Accessor accessor = factory.buildAccessor(countField, EMPTY_NON_STANDARD_GETTERS, "uniqueCount");
        assertNull("Accessor should be null for non‑boolean field", accessor);
    }

    @Test
    public void testBuildAccessorCreatesMethodAccessorForPrimitiveBoolean() throws Exception {
        Field activeField = Sample.class.getDeclaredField("active");
        String uniqueName = "uniqueActive";

        Accessor accessor = factory.buildAccessor(activeField, EMPTY_NON_STANDARD_GETTERS, uniqueName);
        assertNotNull("Accessor should not be null for primitive boolean field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should follow the 'is' convention", "isActive", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", uniqueName, accessor.getUniqueFieldName());
        assertEquals("Declaring class must be Sample", Sample.class, accessor.getDeclaringClass());
        assertEquals("Field type must be primitive boolean", boolean.class, accessor.getFieldType());

        // Verify that the accessor can retrieve the correct value via the isActive() method
        Sample instance = new Sample(true, Boolean.FALSE, 10);
        Object retrieved = accessor.retrieve(instance);
        assertEquals("Retrieved value must match the field value", true, retrieved);
        assertNotNull("MethodHandle should be present", accessor.getMethodHandle());
    }

    @Test
    public void testBuildAccessorCreatesMethodAccessorForWrapperBoolean() throws Exception {
        Field enabledField = Sample.class.getDeclaredField("enabled");
        String uniqueName = "uniqueEnabled";

        Accessor accessor = factory.buildAccessor(enabledField, EMPTY_NON_STANDARD_GETTERS, uniqueName);
        assertNotNull("Accessor should not be null for Boolean wrapper field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should follow the 'is' convention", "isEnabled", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", uniqueName, accessor.getUniqueFieldName());
        assertEquals("Declaring class must be Sample", Sample.class, accessor.getDeclaringClass());
        assertEquals("Field type must be Boolean", Boolean.class, accessor.getFieldType());

        // Verify that the accessor can retrieve the correct value via the isEnabled() method
        Sample instance = new Sample(false, Boolean.TRUE, 5);
        Object retrieved = accessor.retrieve(instance);
        assertEquals("Retrieved value must match the field value", Boolean.TRUE, retrieved);
        assertNotNull("MethodHandle should be present", accessor.getMethodHandle());
    }

    @Test
    public void testBuildAccessorWithEmptyNonStandardGettersMapDoesNotAffectResult() throws Exception {
        // This test ensures that passing a non‑null but empty map does not change the behaviour.
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        Field activeField = Sample.class.getDeclaredField("active");
        Accessor accessor = factory.buildAccessor(activeField, emptyMap, "uniqueActive2");
        assertNotNull("Accessor should still be created when an empty map is supplied", accessor);
        assertEquals("isActive", accessor.getFieldOrMethodName());
    }
}
