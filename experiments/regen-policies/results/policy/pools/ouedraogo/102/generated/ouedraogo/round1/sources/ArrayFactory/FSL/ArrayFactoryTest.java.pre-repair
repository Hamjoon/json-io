package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.TypeUtilities;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /** Simple {@link Converter} that performs a few basic conversions needed for the tests. */
    private static class SimpleConverter extends Converter {
        @Override
        public Object convert(Object source, Class<?> target) {
            if (source == null) {
                // For wrapper types return null, for primitives return default value
                if (target.isPrimitive()) {
                    if (target == boolean.class) return false;
                    if (target == byte.class) return (byte)0;
                    if (target == short.class) return (short)0;
                    if (target == int.class) return 0;
                    if (target == long.class) return 0L;
                    if (target == float.class) return 0f;
                    if (target == double.class) return 0d;
                    if (target == char.class) return '\0';
                }
                return null;
            }

            // direct assignable
            if (target.isInstance(source)) {
                return source;
            }

            // Number → primitive wrapper conversion
            if (source instanceof Number) {
                Number n = (Number) source;
                if (target == Integer.class) return n.intValue();
                if (target == Long.class)    return n.longValue();
                if (target == Short.class)   return n.shortValue();
                if (target == Byte.class)    return n.byteValue();
                if (target == Float.class)   return n.floatValue();
                if (target == Double.class)  return n.doubleValue();
            }

            // String → number conversion
            if (source instanceof String) {
                String s = (String) source;
                try {
                    if (target == Integer.class) return Integer.valueOf(s);
                    if (target == Long.class)    return Long.valueOf(s);
                    if (target == Short.class)   return Short.valueOf(s);
                    if (target == Byte.class)    return Byte.valueOf(s);
                    if (target == Float.class)   return Float.valueOf(s);
                    if (target == Double.class)  return Double.valueOf(s);
                } catch (NumberFormatException ignored) {
                }
                if (target == String.class) return s;
            }

            // Fallback – use toString()
            if (target == String.class) {
                return source.toString();
            }

            return source;
        }
    }

    /** Minimal concrete {@link Resolver} required to exercise {@link ArrayFactory}. */
    private static class TestResolver extends Resolver {
        public TestResolver(Converter converter) {
            super(null, null, converter);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return o; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(Type suggestedType, java.util.List<Object> list) { return null; }
    }

    /** Helper to create a resolver that uses {@link SimpleConverter}. */
    private static Resolver createResolver() {
        return new TestResolver(new SimpleConverter());
    }

    @Test
    public void testGetTypeAndIsObjectFinal() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertEquals(String[].class, factory.getType());
        assertTrue(factory.isObjectFinal());
    }

    @Test
    public void testNewInstanceWithNullItems() {
        JsonObject jObj = new JsonObject();
        // leave items as null (default)
        Resolver resolver = createResolver();

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        Object result = factory.newInstance(String[].class, jObj, resolver);
        assertNull("Result should be null when JsonObject items are null", result);
    }

    @Test
    public void testNewInstanceWithSimpleValues_StringArray() {
        JsonObject jObj = new JsonObject();
        Object[] items = new Object[] { "alpha", "beta", "gamma" };
        jObj.setItems(items);

        Resolver resolver = createResolver();
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        Object result = factory.newInstance(String[].class, jObj, resolver);

        assertTrue(result instanceof String[]);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, (String[]) result);
    }

    @Test
    public void testNewInstanceWithWrapperIntegers() {
        JsonObject jObj = new JsonObject();
        Object[] items = new Object[] { 1, 2, null, 4 };
        jObj.setItems(items);

        Resolver resolver = createResolver();
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Object result = factory.newInstance(Integer[].class, jObj, resolver);

        assertTrue(result instanceof Integer[]);
        Integer[] expected = new Integer[] { 1, 2, null, 4 };
        assertArrayEquals(expected, (Integer[]) result);
    }

    @Test
    public void testNewInstanceWithJsonObjectValues() {
        // Create a JsonObject that holds a String value which must be converted to Integer
        JsonObject inner = new JsonObject();
        inner.setValue("42");               // hasValue() will be true, getValue() returns "42"

        JsonObject jObj = new JsonObject();
        Object[] items = new Object[] { inner };
        jObj.setItems(items);

        Resolver resolver = createResolver();
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Object result = factory.newInstance(Integer[].class, jObj, resolver);

        assertTrue(result instanceof Integer[]);
        Integer[] array = (Integer[]) result;
        assertEquals(1, array.length);
        assertEquals(Integer.valueOf(42), array[0]);
    }

    @Test
    public void testNewInstanceWithMixedJsonObjectAndRawValues() {
        JsonObject inner = new JsonObject();
        inner.setValue("7"); // will be converted to Integer

        JsonObject jObj = new JsonObject();
        Object[] items = new Object[] { inner, 13, null };
        jObj.setItems(items);

        Resolver resolver = createResolver();
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Object result = factory.newInstance(Integer[].class, jObj, resolver);

        assertTrue(result instanceof Integer[]);
        Integer[] array = (Integer[]) result;
        assertArrayEquals(new Integer[] { 7, 13, null }, array);
    }
}
