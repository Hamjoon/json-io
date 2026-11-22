package com.cedarsoftware.io.factory;
import com.cedarsoftware.io.reflect.Injector;


import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Array;

/**
 * Unit tests for {@link ArrayFactory}.
 *
 * The tests use a minimal concrete {@link Resolver} implementation
 * ( {@link TestResolver}) together with a tiny {@link Converter}
 * implementation ( {@link TestConverter}) that can handle the
 * conversions required by the test scenarios.
 */
public class ArrayFactoryTest {

    /* --------------------------------------------------------------
     * Helper classes – a very small Converter and a concrete Resolver
     * -------------------------------------------------------------- */
    private static class TestConverter extends Converter {
        @Override
        public Object convert(Object value, Class<?> target) {
            if (value == null) {
                return null;
            }
            // Direct assignment
            if (target.isInstance(value)) {
                return value;
            }
            // Primitive / wrapper conversions
            if ((target == Integer.class || target == int.class) && value instanceof Number) {
                return ((Number) value).intValue();
            }
            if ((target == Long.class || target == long.class) && value instanceof Number) {
                return ((Number) value).longValue();
            }
            if ((target == Double.class || target == double.class) && value instanceof Number) {
                return ((Number) value).doubleValue();
            }
            if ((target == Float.class || target == float.class) && value instanceof Number) {
                return ((Number) value).floatValue();
            }
            // String → Number (simple case)
            if (value instanceof String) {
                String s = (String) value;
                if (target == Integer.class || target == int.class) {
                    return Integer.valueOf(s);
                }
                if (target == Long.class || target == long.class) {
                    return Long.valueOf(s);
                }
                if (target == Double.class || target == double.class) {
                    return Double.valueOf(s);
                }
                if (target == Float.class || target == float.class) {
                    return Float.valueOf(s);
                }
            }
            // Fallback – try casting (may throw ClassCastException)
            return target.cast(value);
        }
    }

    /** Minimal concrete Resolver – only the methods used by ArrayFactory are needed. */
    private static class TestResolver extends Resolver {
        private final TestConverter converter = new TestConverter();

        public TestResolver() {
            // The protected Resolver constructor expects (ReadOptions, ReferenceTracker, Converter)
            // We pass null for the first two because the tests never use them.
            super(null, null, new TestConverter());
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // No‑op for tests
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // No‑op for tests
        }

        @Override
        public Converter getConverter() {
            return converter;
        }
    }

    /* --------------------------------------------------------------
     * 1.  Public method tests (basic functionality)
     * -------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetType() {
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        assertEquals(Integer[].class, factory.getType());
    }

    @Test
    public void testIsObjectFinal() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertTrue(factory.isObjectFinal());
    }

    @Test
    public void testNewInstance_NullJsonArray_ReturnsNull() {
        JsonObject json = new JsonObject();
        json.setJsonArray(null);                // items == null
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(null, json, new TestResolver());
        assertNull(result);
        // JsonObject target should also be null (set by the factory)
        assertNull(json.getTarget());
    }

    @Test
    public void testNewInstance_EmptyArray_ReturnsEmptyArray() {
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[0]);       // empty array
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        String[] result = factory.newInstance(null, json, new TestResolver());
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void testNewInstance_PrimitiveWrapperArray() {
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{1, 2, 3});   // Numbers → Integer[]
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(null, json, new TestResolver());
        assertArrayEquals(new Integer[]{1, 2, 3}, result);
    }

    @Test
    public void testNewInstance_ArrayWithNullElements() {
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{null, 5, null});
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(null, json, new TestResolver());
        assertArrayEquals(new Integer[]{null, 5, null}, result);
    }

    /* --------------------------------------------------------------
     * 2.  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void testNewInstance_NullElementsHandledCorrectly() {
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{null, null, null});
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        String[] result = factory.newInstance(null, json, new TestResolver());
        assertArrayEquals(new String[]{null, null, null}, result);
    }

    @Test
    public void testNewInstance_StringValuesConvertedToIntegers_FallbackConversion() {
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[]{"42", "7", "0"}); // Strings, not Integers
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = factory.newInstance(null, json, new TestResolver());
        assertArrayEquals(new Integer[]{42, 7, 0}, result);
    }

    /**
     * Simulates a JsonObject element that carries an explicit {@code @type}
     * hint. The hint forces the factory to convert the inner value to the hinted type.
     */
    @Test
    public void testNewInstance_JsonObjectWithExplicitType() {
        // inner JsonObject: {@type:java.lang.Long, value:123}
        JsonObject inner = new JsonObject();
        inner.put("@type", Long.class);
        inner.put("value", 123);               // plain Number, will be converted to Long

        JsonObject outer = new JsonObject();
        outer.setJsonArray(new Object[]{inner});

        ArrayFactory<Long[]> factory = new ArrayFactory<>(Long[].class);
        Long[] result = factory.newInstance(null, outer, new TestResolver());
        assertArrayEquals(new Long[]{123L}, result);
    }

    @Test
    public void testNewInstance_ZeroLengthArray() {
        JsonObject json = new JsonObject();
        json.setJsonArray(new Object[0]);
        ArrayFactory<Double[]> factory = new ArrayFactory<>(Double[].class);
        Double[] result = factory.newInstance(null, json, new TestResolver());
        assertNotNull(result);
        assertEquals(0, result.length);
    }
}
