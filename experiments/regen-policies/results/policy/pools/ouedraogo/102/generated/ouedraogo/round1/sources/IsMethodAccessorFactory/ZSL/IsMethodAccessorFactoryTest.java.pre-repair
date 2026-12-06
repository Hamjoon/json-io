package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactoryTest {

    /*--------------------------------------------------------------------
     * Helper classes used by the tests
     *--------------------------------------------------------------------*/
    public static class BooleanPrimitiveSample {
        private boolean active;

        public boolean isActive() {
            return active;
        }

        public void setActive(boolean active) {
            this.active = active;
        }
    }

    public static class BooleanWrapperSample {
        private Boolean enabled;

        public Boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }
    }

    public static class NonBooleanSample {
        private int count;

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    /*--------------------------------------------------------------------
     * Tests for the static createIsName(...) utility method
     *--------------------------------------------------------------------*/
    @Test
    public void testCreateIsNameSimpleLowerCase() {
        assertEquals("isFoo", IsMethodAccessorFactory.createIsName("foo"));
    }

    @Test
    public void testCreateIsNameSingleCharacter() {
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
    }

    @Test
    public void testCreateIsNameAlreadyCapitalized() {
        assertEquals("isBar", IsMethodAccessorFactory.createIsName("Bar"));
    }

    @Test
    public void testCreateIsNameMixedCase() {
        assertEquals("isMyField", IsMethodAccessorFactory.createIsName("myField"));
    }

    /*--------------------------------------------------------------------
     * Tests for buildAccessor(...) when the field type is boolean primitive
     *--------------------------------------------------------------------*/
    @Test
    public void testBuildAccessorForBooleanPrimitive() throws Exception {
        // Arrange
        Field field = BooleanPrimitiveSample.class.getDeclaredField("active");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        String uniqueFieldName = "active-unique";

        AccessorFactory factory = new IsMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert
        assertNotNull("Accessor should not be null for boolean primitive field", accessor);
        assertTrue("Accessor should be a method accessor", accessor.isMethod());
        assertEquals("Method name should be generated correctly", "isActive", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", uniqueFieldName, accessor.getUniqueFieldName());

        // Verify that retrieve() actually calls the generated accessor method
        BooleanPrimitiveSample instance = new BooleanPrimitiveSample();
        instance.setActive(true);
        Object value = accessor.retrieve(instance);
        assertEquals(Boolean.TRUE, value);
    }

    /*--------------------------------------------------------------------
     * Tests for buildAccessor(...) when the field type is Boolean wrapper
     *--------------------------------------------------------------------*/
    @Test
    public void testBuildAccessorForBooleanWrapper() throws Exception {
        // Arrange
        Field field = BooleanWrapperSample.class.getDeclaredField("enabled");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        String uniqueFieldName = "enabled-unique";

        AccessorFactory factory = new IsMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert
        assertNotNull("Accessor should not be null for Boolean wrapper field", accessor);
        assertTrue("Accessor should be a method accessor", accessor.isMethod());
        assertEquals("Method name should be generated correctly", "isEnabled", accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", uniqueFieldName, accessor.getUniqueFieldName());

        // Verify retrieval
        BooleanWrapperSample instance = new BooleanWrapperSample();
        instance.setEnabled(Boolean.FALSE);
        Object value = accessor.retrieve(instance);
        assertEquals(Boolean.FALSE, value);
    }

    /*--------------------------------------------------------------------
     * Tests for buildAccessor(...) when the field type is NOT boolean
     *--------------------------------------------------------------------*/
    @Test
    public void testBuildAccessorReturnsNullForNonBoolean() throws Exception {
        // Arrange
        Field field = NonBooleanSample.class.getDeclaredField("count");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        String uniqueFieldName = "count-unique";

        AccessorFactory factory = new IsMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, uniqueFieldName);

        // Assert
        assertNull("Accessor should be null for non-boolean field", accessor);
    }

    /*--------------------------------------------------------------------
     * Additional sanity check: ensure that the factory never uses the
     * nonStandardGetters map (the current implementation ignores it).
     *--------------------------------------------------------------------*/
    @Test
    public void testBuildAccessorIgnoresNonStandardGettersMap() throws Exception {
        // Arrange a non‑standard getters map that would normally affect other factories
        Map<String, String> inner = new HashMap<>();
        inner.put("count", "getCount");
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        nonStandardGetters.put(NonBooleanSample.class, inner);

        Field field = BooleanPrimitiveSample.class.getDeclaredField("active");

        AccessorFactory factory = new IsMethodAccessorFactory();

        // Act
        Accessor accessor = factory.buildAccessor(field, nonStandardGetters, "ignored-unique");

        // Assert – the map should not influence the result
        assertNotNull(accessor);
        assertEquals("isActive", accessor.getFieldOrMethodName());
    }
}
