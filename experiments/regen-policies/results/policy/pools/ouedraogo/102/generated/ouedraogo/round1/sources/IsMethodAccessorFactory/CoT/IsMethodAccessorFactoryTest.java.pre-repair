package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactoryTest {

    // ----------------------------------------------------------------------
    // Helper class used to obtain Field objects for testing
    // ----------------------------------------------------------------------
    private static class Sample {
        public boolean boolField;
        public Boolean boolObjField;
        public int intField;
        public String stringField;
        public boolean a;               // single‑character name
        public boolean IsActive;        // already capitalised first letter
        public boolean _hidden;         // leading underscore
    }

    // ----------------------------------------------------------------------
    // 1. Tests for the public instance method buildAccessor(...)
    // ----------------------------------------------------------------------
    @Test
    public void testBuildAccessorReturnsAccessorForPrimitiveBoolean() throws Exception {
        Field field = Sample.class.getDeclaredField("boolField");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "uniqueBool");

        assertNotNull("Accessor should be created for primitive boolean field", accessor);
        assertTrue("Accessor should represent a method accessor", accessor.isMethod());
        assertEquals("Method name should follow isX convention",
                IsMethodAccessorFactory.createIsName(field.getName()),
                accessor.getFieldOrMethodName());
        assertEquals("Unique field name must be preserved", "uniqueBool", accessor.getUniqueFieldName());
    }

    @Test
    public void testBuildAccessorReturnsAccessorForBooleanObject() throws Exception {
        Field field = Sample.class.getDeclaredField("boolObjField");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "uniqueBoolObj");

        assertNotNull("Accessor should be created for Boolean object field", accessor);
        assertEquals("Method name should follow isX convention",
                IsMethodAccessorFactory.createIsName(field.getName()),
                accessor.getFieldOrMethodName());
    }

    @Test
    public void testBuildAccessorReturnsNullForNonBooleanField() throws Exception {
        Field field = Sample.class.getDeclaredField("intField");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), "uniqueInt");

        assertNull("Accessor must be null for non‑boolean field types", accessor);
    }

    @Test
    public void testBuildAccessorRespectsUniqueFieldName() throws Exception {
        Field field = Sample.class.getDeclaredField("boolField");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        String uniqueName = "myUniqueName";
        Accessor accessor = factory.buildAccessor(field, Collections.emptyMap(), uniqueName);

        assertNotNull(accessor);
        assertEquals(uniqueName, accessor.getUniqueFieldName());
    }

    @Test(expected = NullPointerException.class)
    public void testBuildAccessorNullFieldThrowsNPE() {
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();
        factory.buildAccessor(null, Collections.emptyMap(), "any");
    }

    @Test
    public void testBuildAccessorIgnoresNonStandardGettersParameter() throws Exception {
        // The current implementation does not use the nonStandardGetters map.
        // Verify that passing a populated map does not affect the result.
        Field field = Sample.class.getDeclaredField("boolField");
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        Map<Class<?>, Map<String, String>> nonStandard = new HashMap<>();
        Map<String, String> inner = new HashMap<>();
        inner.put("boolField", "getBool");
        nonStandard.put(Sample.class, inner);

        Accessor accessor = factory.buildAccessor(field, nonStandard, "unique");
        assertNotNull(accessor);
    }

    // ----------------------------------------------------------------------
    // 2. Tests for the static utility method createIsName(...)
    // ----------------------------------------------------------------------
    @Test
    public void testCreateIsNameStandard() {
        assertEquals("isFoo", IsMethodAccessorFactory.createIsName("foo"));
        assertEquals("isBar", IsMethodAccessorFactory.createIsName("bar"));
    }

    @Test
    public void testCreateIsNameSingleCharacter() {
        assertEquals("isA", IsMethodAccessorFactory.createIsName("a"));
        assertEquals("isZ", IsMethodAccessorFactory.createIsName("z"));
    }

    @Test
    public void testCreateIsNameAlreadyCapitalized() {
        assertEquals("isActive", IsMethodAccessorFactory.createIsName("Active"));
        // The method simply upper‑cases the first character; if it is already uppercase,
        // the result stays the same.
        assertEquals("isIsActive", IsMethodAccessorFactory.createIsName("isActive"));
    }

    @Test
    public void testCreateIsNameWithUnderscore() {
        assertEquals("is_hidden", IsMethodAccessorFactory.createIsName("_hidden"));
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsNameEmptyStringThrowsException() {
        IsMethodAccessorFactory.createIsName("");
    }

    @Test(expected = NullPointerException.class)
    public void testCreateIsNameNullThrowsException() {
        IsMethodAccessorFactory.createIsName(null);
    }
}
