package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IsMethodAccessorFactoryTest {

    // -------------------------------------------------------------------------
    // Helper classes used only for reflection in the tests
    // -------------------------------------------------------------------------
    private static class Sample {
        public boolean primitiveBool;
        public Boolean wrapperBool;
        public int notBool;
        public String notBoolObj;
        public boolean i;               // single‑letter field name
        public boolean _hidden;         // field name starting with underscore
    }

    // -------------------------------------------------------------------------
    // Tests for the static utility method createIsName(...)
    // -------------------------------------------------------------------------

    @Test
    public void testCreateIsNameStandardField() {
        String result = IsMethodAccessorFactory.createIsName("active");
        assertThat(result, is("isActive"));
    }

    @Test
    public void testCreateIsNameAlreadyUppercase() {
        // Field name already begins with an upper‑case letter
        String result = IsMethodAccessorFactory.createIsName("Enabled");
        assertThat(result, is("isEnabled"));
    }

    @Test
    public void testCreateIsNameSingleLetter() {
        // Edge case: single character field name
        String result = IsMethodAccessorFactory.createIsName("x");
        assertThat(result, is("isX"));
    }

    @Test
    public void testCreateIsNameStartsWithUnderscore() {
        // Underscore is a valid Java identifier character
        String result = IsMethodAccessorFactory.createIsName("_hidden");
        // '_' is left unchanged, only the next character is capitalised
        assertThat(result, is("is_Hidden"));
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void testCreateIsNameEmptyStringThrowsException() {
        // An empty field name should cause a StringIndexOutOfBoundsException
        IsMethodAccessorFactory.createIsName("");
    }

    // -------------------------------------------------------------------------
    // Tests for the instance method buildAccessor(...)
    // -------------------------------------------------------------------------

    private final IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

    private Map<Class<?>, Map<String, String>> emptyNonStandardGetters() {
        return Collections.emptyMap();
    }

    @Test
    public void testBuildAccessorForPrimitiveBoolean() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("primitiveBool");
        Accessor accessor = factory.buildAccessor(field, emptyNonStandardGetters(), "uniquePrimitive");

        assertNotNull("Accessor should be created for primitive boolean", accessor);
        assertTrue("Accessor must represent a method accessor", accessor.isMethod());
        assertThat(accessor.getFieldOrMethodName(), is("isPrimitiveBool"));
        assertThat(accessor.getUniqueFieldName(), is("uniquePrimitive"));
        assertThat(accessor.getDeclaringClass(), is((Class<?>) Sample.class));
        assertThat(accessor.getFieldType(), anyOf(is(boolean.class), is(Boolean.class)));
    }

    @Test
    public void testBuildAccessorForWrapperBoolean() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("wrapperBool");
        Accessor accessor = factory.buildAccessor(field, emptyNonStandardGetters(), "uniqueWrapper");

        assertNotNull("Accessor should be created for Boolean wrapper", accessor);
        assertTrue("Accessor must represent a method accessor", accessor.isMethod());
        assertThat(accessor.getFieldOrMethodName(), is("isWrapperBool"));
        assertThat(accessor.getUniqueFieldName(), is("uniqueWrapper"));
    }

    @Test
    public void testBuildAccessorReturnsNullForNonBooleanPrimitive() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("notBool");
        Accessor accessor = factory.buildAccessor(field, emptyNonStandardGetters(), "uniqueInt");

        assertNull("Accessor should be null for non‑boolean primitive", accessor);
    }

    @Test
    public void testBuildAccessorReturnsNullForNonBooleanObject() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("notBoolObj");
        Accessor accessor = factory.buildAccessor(field, emptyNonStandardGetters(), "uniqueString");

        assertNull("Accessor should be null for non‑boolean object type", accessor);
    }

    @Test
    public void testBuildAccessorHandlesSingleLetterField() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("i");
        Accessor accessor = factory.buildAccessor(field, emptyNonStandardGetters(), "uniqueSingle");

        assertNotNull(accessor);
        assertThat(accessor.getFieldOrMethodName(), is("isI"));
    }

    @Test
    public void testBuildAccessorHandlesUnderscorePrefix() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("_hidden");
        Accessor accessor = factory.buildAccessor(field, emptyNonStandardGetters(), "uniqueUnderscore");

        assertNotNull(accessor);
        // According to createIsName implementation, '_' stays, next char capitalised
        assertThat(accessor.getFieldOrMethodName(), is("is_Hidden"));
    }

    // -------------------------------------------------------------------------
    // Additional sanity check: ensure the factory never mutates the supplied map
    // -------------------------------------------------------------------------

    @Test
    public void testBuildAccessorDoesNotModifyNonStandardGettersMap() throws NoSuchFieldException {
        Map<String, String> inner = new HashMap<>();
        inner.put("dummy", "value");
        Map<Class<?>, Map<String, String>> map = new HashMap<>();
        map.put(Sample.class, inner);

        // Keep a copy of the original map for later comparison
        Map<Class<?>, Map<String, String>> original = new HashMap<>(map);
        Map<String, String> originalInner = new HashMap<>(inner);

        Field field = Sample.class.getDeclaredField("primitiveBool");
        factory.buildAccessor(field, map, "uniqueCheck");

        // The outer map reference should still contain the same key
        assertThat(map.keySet(), is(equalTo(original.keySet())));
        // The inner map should be unchanged
        assertThat(map.get(Sample.class), is(equalTo(originalInner)));
    }
}
