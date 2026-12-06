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
     * Helper bean with a primitive boolean field and a matching "is" accessor.
     */
    public static class PrimitiveBean {
        private boolean active;

        public PrimitiveBean(boolean active) {
            this.active = active;
        }

        public boolean isActive() {
            return active;
        }
    }

    /**
     * Helper bean with a Boolean wrapper field and a matching "is" accessor.
     */
    public static class WrapperBean {
        private Boolean enabled;

        public WrapperBean(Boolean enabled) {
            this.enabled = enabled;
        }

        public Boolean isEnabled() {
            return enabled;
        }
    }

    /**
     * Helper bean with a non‑boolean field (int) – there is no "is" accessor for it.
     */
    public static class NonBooleanBean {
        private int count;

        public NonBooleanBean(int count) {
            this.count = count;
        }

        public int getCount() {
            return count;
        }
    }

    /**
     * Test that {@link IsMethodAccessorFactory#createIsName(String)} creates the correct
     * method name for a regular lower‑case field name.
     */
    @Test
    public void testCreateIsNameSimple() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
    }

    /**
     * Test that {@code createIsName} correctly handles a field name that already starts
     * with an upper‑case character.
     */
    @Test
    public void testCreateIsNameUpperCaseFirstChar() {
        assertEquals("isURL", IsMethodAccessorFactory.createIsName("URL"));
        assertEquals("isX", IsMethodAccessorFactory.createIsName("x"));
    }

    /**
     * Edge case: empty field name should throw {@link StringIndexOutOfBoundsException}
     * because {@code charAt(0)} is illegal.
     */
    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsNameEmptyString() {
        IsMethodAccessorFactory.createIsName("");
    }

    /**
     * Verify that {@link IsMethodAccessorFactory#buildAccessor(Field,Map,String)} returns
     * {@code null} for a field that is not boolean nor Boolean.
     */
    @Test
    public void testBuildAccessorNonBooleanFieldReturnsNull() throws NoSuchFieldException {
        // Obtain the 'count' field from NonBooleanBean (type int)
        Field intField = NonBooleanBean.class.getDeclaredField("count");

        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(intField,
                Collections.emptyMap(),
                "uniqueIntField");

        assertNull("Accessor should be null for non‑boolean field", accessor);
    }

    /**
     * Verify that a primitive {@code boolean} field produces a method accessor
     * whose method name follows the "isX" convention.
     */
    @Test
    public void testBuildAccessorPrimitiveBoolean() throws NoSuchFieldException {
        Field boolField = PrimitiveBean.class.getDeclaredField("active");

        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(boolField,
                Collections.emptyMap(),
                "uniqueActive");

        assertNotNull("Accessor should not be null for primitive boolean field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be generated via createIsName",
                IsMethodAccessorFactory.createIsName("active"),
                accessor.getFieldOrMethodName());
        assertEquals("Unique field name should be preserved",
                "uniqueActive", accessor.getUniqueFieldName());

        // Verify that the accessor actually retrieves the value via the generated method.
        PrimitiveBean bean = new PrimitiveBean(true);
        Object retrieved = accessor.retrieve(bean);
        assertEquals(Boolean.TRUE, retrieved);
    }

    /**
     * Verify that a {@code Boolean} wrapper field also produces a method accessor with
     * the correct "isX" method name.
     */
    @Test
    public void testBuildAccessorWrapperBoolean() throws NoSuchFieldException {
        Field wrapperField = WrapperBean.class.getDeclaredField("enabled");

        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(wrapperField,
                Collections.emptyMap(),
                "uniqueEnabled");

        assertNotNull("Accessor should not be null for Boolean wrapper field", accessor);
        assertTrue("Accessor should represent a method", accessor.isMethod());
        assertEquals("Method name should be generated via createIsName",
                IsMethodAccessorFactory.createIsName("enabled"),
                accessor.getFieldOrMethodName());
        assertEquals("Unique field name should be preserved",
                "uniqueEnabled", accessor.getUniqueFieldName());

        // Verify retrieval of a non‑null Boolean value.
        WrapperBean bean = new WrapperBean(Boolean.FALSE);
        Object retrieved = accessor.retrieve(bean);
        assertEquals(Boolean.FALSE, retrieved);
    }

    /**
     * Verify that the factory works correctly when a non‑standard getter map is supplied.
     * In this class the map is ignored for boolean fields, but we still pass a non‑empty
     * map to ensure that no exception is thrown.
     */
    @Test
    public void testBuildAccessorWithNonStandardGettersMap() throws NoSuchFieldException {
        // Build a map that pretends to contain a non‑standard getter for Integer.class,
        // which should be irrelevant for boolean handling.
        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        Map<String, String> intMap = new HashMap<>();
        intMap.put("count", "getCount");
        nonStandard.put(Integer.class, intMap);

        Field boolField = PrimitiveBean.class.getDeclaredField("active");

        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(boolField, nonStandard, "uniqueActive2");

        assertNotNull("Accessor should still be created despite non‑standard map", accessor);
        assertEquals("isActive", accessor.getFieldOrMethodName());
    }
}
