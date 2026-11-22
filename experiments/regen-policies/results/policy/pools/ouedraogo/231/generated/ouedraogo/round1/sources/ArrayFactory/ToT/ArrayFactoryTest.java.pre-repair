package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ArrayFactoryTest {

    /** -----------------------------------------------------------------
     *  Simple Converter that mimics the behaviour needed for the tests.
     *  It returns the source unchanged when the target type is compatible,
     *  otherwise it attempts a very small set of conversions (e.g. to String
     *  or primitive wrappers).
     *  ----------------------------------------------------------------- */
    private static class SimpleConverter extends Converter {
        @Override
        public Object convert(Object source, Class<?> targetClass) {
            if (source == null) {
                return null;
            }
            // already the correct type
            if (targetClass.isInstance(source)) {
                return source;
            }
            // convert anything to String via toString()
            if (targetClass == String.class) {
                return source.toString();
            }
            // convert Number -> wrapper types (int, long, double, etc.)
            if (source instanceof Number) {
                Number n = (Number) source;
                if (targetClass == Integer.class) return n.intValue();
                if (targetClass == Long.class) return n.longValue();
                if (targetClass == Double.class) return n.doubleValue();
                if (targetClass == Float.class) return n.floatValue();
                if (targetClass == Short.class) return n.shortValue();
                if (targetClass == Byte.class) return n.byteValue();
            }
            // fallback – return the source unchanged (may cause later failure)
            return source;
        }
    }

    /** -----------------------------------------------------------------
     *  Minimal concrete Resolver needed for the tests.  All abstract
     *  methods are given no‑op implementations because the ArrayFactory
     *  only uses getConverter().
     *  ----------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new SimpleConverter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // not needed for these tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return o;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // not needed for these tests
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // not needed for these tests
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null;
        }
    }

    private final TestResolver resolver = new TestResolver();

    /** --------------------------------------------------------------
     *  1.  When the JsonObject contains a null items array the factory
     *      must set the target to null and return null.
     *  -------------------------------------------------------------- */
    @Test
    public void testNewInstance_NullItems() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(null);               // simulate missing array in JSON

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        String[] result = factory.newInstance(String[].class, jObj, resolver);

        assertNull("Result should be null when items are null", result);
        assertNull("JsonObject target should also be null", jObj.setTarget(null));
    }

    /** --------------------------------------------------------------
     *  2.  Normal case – an array of compatible objects (Strings) is
     *      copied into a new String[] instance.
     *  -------------------------------------------------------------- */
    @Test
    public void testNewInstance_StringArray() {
        JsonObject jObj = new JsonObject();
        Object[] source = new Object[]{"alpha", null, "gamma"};
        jObj.setItems(source);

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        String[] result = factory.newInstance(String[].class, jObj, resolver);

        assertArrayEquals("The resulting String array should match the source",
                new String[]{"alpha", null, "gamma"}, result);
        // also verify that the JsonObject target was set to the same array
        assertSame("JsonObject target should be the created array", result, jObj.setTarget(result));
    }

    /** --------------------------------------------------------------
     *  3.  When the component type is String but the source items are
     *      Integer objects, Array.set will throw an IllegalArgumentException.
     *      The factory must fall back to the converter, which converts the
     *      Integer to its String representation.
     *  -------------------------------------------------------------- */
    @Test
    public void testNewInstance_FallbackConversion() {
        JsonObject jObj = new JsonObject();
        Object[] source = new Object[]{1, 2, 3};
        jObj.setItems(source);

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        String[] result = factory.newInstance(String[].class, jObj, resolver);

        assertArrayEquals("Converter should turn integers into their string form",
                new String[]{"1", "2", "3"}, result);
    }

    /** --------------------------------------------------------------
     *  4.  Verify that getType() returns the exact class that was supplied
     *      to the constructor.
     *  -------------------------------------------------------------- */
    @Test
    public void testGetType() {
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        assertEquals("getType() must return the class supplied at construction",
                Integer[].class, factory.getType());
    }

    /** --------------------------------------------------------------
     *  5.  isObjectFinal() is documented to always return true.
     *  -------------------------------------------------------------- */
    @Test
    public void testIsObjectFinal() {
        ArrayFactory<double[]> factory = new ArrayFactory<>(double[].class);
        assertTrue("isObjectFinal() must always return true", factory.isObjectFinal());
    }

    /** --------------------------------------------------------------
     *  6.  Edge case – empty items array should produce an empty array of the
     *      correct component type.
     *  -------------------------------------------------------------- */
    @Test
    public void testNewInstance_EmptyArray() {
        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[0]);

        ArrayFactory<Long[]> factory = new ArrayFactory<>(Long[].class);
        Long[] result = factory.newInstance(Long[].class, jObj, resolver);

        assertNotNull("Resulting array must not be null", result);
        assertEquals("Resulting array length must be zero", 0, result.length);
    }
}
