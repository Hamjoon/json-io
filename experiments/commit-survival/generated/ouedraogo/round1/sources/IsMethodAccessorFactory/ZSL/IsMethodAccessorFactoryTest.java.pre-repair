package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IsMethodAccessorFactoryTest {

    /* --------------------------------------------------------------
     * Helper classes used to obtain Field objects for the tests
     * -------------------------------------------------------------- */
    private static class SamplePrimitives {
        public boolean active;
        public int count;
        public Boolean enabled;
        public String name;
        public boolean _hidden;
        public boolean A;          // single‑letter field name
        public boolean isReady;   // field already starts with “is”
    }

    /* --------------------------------------------------------------
     * Tests for the static utility method createIsName(...)
     * -------------------------------------------------------------- */
    @Test
    public void testCreateIsNameStandard() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("active"));
        assertEquals("isEnabled", IsMethodAccessorFactory.createIsName("enabled"));
    }

    @Test
    public void testCreateIsNameSingleCharacter() {
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
        assertEquals("isZ", IsMethodAccessorFactory.createIsName("z"));
    }

    @Test
    public void testCreateIsNameAlreadyUpperCaseFirstChar() {
        // First character is already uppercase – the method should keep it uppercase.
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("Active"));
    }

    @Test
    public void testCreateIsNameWithUnderscorePrefix() {
        // Underscore is not altered by Character.toUpperCase.
        assertEquals("is_hidden", IsMethodAccessorFactory.createIsName("_hidden"));
    }

    @Test
    public void testCreateIsNameFieldStartingWithIs() {
        // The method does not try to be clever – it simply prefixes “is”.
        assertEquals("isIsReady", IsMethodAccessorFactory.createIsName("isReady"));
    }

    /* --------------------------------------------------------------
     * Tests for buildAccessor(...)
     * -------------------------------------------------------------- */
    @Test
    public void testBuildAccessorForPrimitiveBoolean() throws Exception {
        Field field = SamplePrimitives.class.getDeclaredField("active");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "uniqueActive");

        assertNotNull("Accessor should be created for primitive boolean", accessor);
        assertTrue("Accessor should be a method accessor", accessor.isMethod());
        assertEquals("Method name must match generated is‑name", "isActive",
                accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be propagated", "uniqueActive",
                accessor.getUniqueFieldName());
        assertEquals("Declaring class must be SamplePrimitives", SamplePrimitives.class,
                accessor.getDeclaringClass());
        assertEquals("Field type must be boolean", boolean.class, accessor.getFieldType());
    }

    @Test
    public void testBuildAccessorForWrapperBoolean() throws Exception {
        Field field = SamplePrimitives.class.getDeclaredField("enabled");
        AccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "uniqueEnabled");

        assertNotNull("Accessor should be created for Boolean wrapper", accessor);
        assertTrue("Accessor should be a method accessor", accessor.isMethod());
        assertEquals("Method name must match generated is‑name", "isEnabled",
                accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be propagated", "uniqueEnabled",
                accessor.getUniqueFieldName());
        assertEquals("Field type must be Boolean", Boolean.class, accessor.getFieldType());
    }

    @Test
    public void testBuildAccessorReturnsNullForNonBoolean() throws Exception {
        Field intField = SamplePrimitives.class.getDeclaredField("count");
        Field stringField = SamplePrimitives.class.getDeclaredField("name");

        AccessorFactory factory = new IsMethodAccessorFactory();

        assertNull("Non‑boolean int field must return null accessor",
                factory.buildAccessor(intField, Collections.emptyMap(), "uniqueCount"));
        assertNull("Non‑boolean String field must return null accessor",
                factory.buildAccessor(stringField, Collections.emptyMap(), "uniqueName"));
    }

    @Test
    public void testBuildAccessorHandlesEdgeCaseFieldNames() throws Exception {
        // field name starting with underscore
        Field underscoreField = SamplePrimitives.class.getDeclaredField("_hidden");
        Accessor accessorUnderscore = new IsMethodAccessorFactory()
                .buildAccessor(underscoreField, Collections.emptyMap(), "uniqueHidden");
        assertNotNull(accessorUnderscore);
        assertEquals("is_hidden", accessorUnderscore.getFieldOrMethodName());

        // single‑character field name
        Field singleCharField = SamplePrimitives.class.getDeclaredField("A");
        Accessor accessorSingle = new IsMethodAccessorFactory()
                .buildAccessor(singleCharField, Collections.emptyMap(), "uniqueA");
        assertNotNull(accessorSingle);
        assertEquals("isA", accessorSingle.getFieldOrMethodName());

        // field that already starts with “is”
        Field isPrefixField = SamplePrimitives.class.getDeclaredField("isReady");
        Accessor accessorIsPrefix = new IsMethodAccessorFactory()
                .buildAccessor(isPrefixField, Collections.emptyMap(), "uniqueIsReady");
        assertNotNull(accessorIsPrefix);
        assertEquals("isIsReady", accessorIsPrefix.getFieldOrMethodName());
    }

    @Test
    public void testBuildAccessorIgnoresNonStandardGettersMap() throws Exception {
        // The implementation does not use the map, but we verify that passing a populated map
        // does not affect the outcome.
        Field field = SamplePrimitives.class.getDeclaredField("active");

        Map<Class<?>, Map<String, String>> nonStandardMap = new HashMap<>();
        Map<String, String> inner = new HashMap<>();
        inner.put("active", "getActive");
        nonStandardMap.put(SamplePrimitives.class, inner);

        Accessor accessor = new IsMethodAccessorFactory()
                .buildAccessor(field, nonStandardMap, "uniqueActiveMap");

        assertNotNull(accessor);
        assertEquals("isActive", accessor.getFieldOrMethodName());
    }
}
