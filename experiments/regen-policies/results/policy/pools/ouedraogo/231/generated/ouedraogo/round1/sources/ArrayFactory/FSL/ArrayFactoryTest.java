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

    /**
     * Simple {@link Converter} implementation that just returns the supplied value
     * (or does a primitive‑boxing conversion when required).  This is sufficient for
     * the {@link ArrayFactory#newInstance} tests because the factory only needs a
     * converter that does not throw.
     */
    private static class IdentityConverter implements Converter {
        @Override
        public Object convert(Object value, Class<?> target) {
            // The JDK's Array.set will perform the necessary primitive conversion,
            // so we simply return the original value.
            return value;
        }
    }

    /**
     * Minimal concrete {@link Resolver}.  All abstract methods are implemented as
     * no‑ops because the {@link ArrayFactory} does not invoke them during the
     * execution of {@code newInstance}.  The only required behaviour is that
     * {@code getConverter()} returns the {@link IdentityConverter} supplied at
     * construction time.
     */
    private static class TestResolver extends Resolver {
        public TestResolver(Converter converter) {
            super(new ReadOptions(), new ReferenceTracker(), converter);
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, Type compType) { return o; }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(Type suggestedType, List<Object> list) { return null; }
    }

    /**
     * Verify that {@link ArrayFactory#getType()} returns the class that was supplied
     * to the constructor and that {@link ArrayFactory#isObjectFinal()} always returns {@code true}.
     */
    @Test
    public void testGetTypeAndIsObjectFinal() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertEquals(String[].class, factory.getType());
        assertTrue("ArrayFactory.isObjectFinal() must always return true", factory.isObjectFinal());
    }

    /**
     * When the {@link JsonObject} contains a {@code null} items array the factory
     * should set the target to {@code null} and return {@code null}.
     */
    @Test
    public void testNewInstanceWithNullItems() {
        JsonObject jObj = new JsonObject();
        // leave items as null (default)
        TestResolver resolver = new TestResolver(new IdentityConverter());

        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);
        Object result = factory.newInstance(Object[].class, jObj, resolver);
        assertNull("Result should be null when JsonObject items are null", result);
    }

    /**
     * Simple array of reference types – the factory must copy the values from the
     * JsonObject's items array into a newly created array of the correct component type.
     */
    @Test
    public void testNewInstanceWithStringArray() {
        JsonObject jObj = new JsonObject();
        Object[] source = new Object[] { "alpha", "beta", "gamma" };
        jObj.setItems(source);

        TestResolver resolver = new TestResolver(new IdentityConverter());

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        Object result = factory.newInstance(String[].class, jObj, resolver);

        assertNotNull("Resulting array must not be null", result);
        assertTrue("Result must be a String[]", result instanceof String[]);
        String[] array = (String[]) result;
        assertArrayEquals("Array contents must match source items", new String[] { "alpha", "beta", "gamma" }, array);
    }

    /**
     * Primitive array handling – the factory creates an {@code int[]} and the
     * {@link java.lang.reflect.Array#set} call must correctly unbox {@link Integer}
     * values supplied in the source items.
     */
    @Test
    public void testNewInstanceWithPrimitiveIntArray() {
        JsonObject jObj = new JsonObject();
        // source contains boxed Integers; the factory should produce an int[]
        Object[] source = new Object[] { Integer.valueOf(10), Integer.valueOf(20), Integer.valueOf(30) };
        jObj.setItems(source);

        TestResolver resolver = new TestResolver(new IdentityConverter());

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        Object result = factory.newInstance(int[].class, jObj, resolver);

        assertNotNull("Resulting array must not be null", result);
        assertTrue("Result must be an int[]", result instanceof int[]);
        int[] intArray = (int[]) result;
        assertArrayEquals("Primitive array must contain the same numeric values",
                new int[] { 10, 20, 30 }, intArray);
    }

    /**
     * The source array may contain {@code null} entries.  The factory must preserve
     * those {@code null}s in the resulting array.
     */
    @Test
    public void testNewInstancePreservesNullElements() {
        JsonObject jObj = new JsonObject();
        Object[] source = new Object[] { "first", null, "third" };
        jObj.setItems(source);

        TestResolver resolver = new TestResolver(new IdentityConverter());

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        Object result = factory.newInstance(String[].class, jObj, resolver);

        assertNotNull(result);
        assertTrue(result instanceof String[]);
        String[] array = (String[]) result;
        assertEquals("first", array[0]);
        assertNull("Second element must be null", array[1]);
        assertEquals("third", array[2]);
    }

    /**
     * When an element in the source array is a {@link JsonObject} that already
     * contains a concrete value, the factory should extract that value,
     * convert it to the component type and store it in the resulting array.
     *
     * This test builds a JsonObject that mimics the structure
     * {@code {@type:"java.lang.Long", value:123}}.  The factory should resolve the
     * inner {@code value} (a {@link Long}) and place it into a {@code Long[]}.
     */
    @Test
    public void testNewInstanceWithJsonObjectElements() {
        // Build a JsonObject that represents a typed value.
        JsonObject typedElement = new JsonObject();
        // According to the library's conventions, a typed JsonObject stores the type
        // under the special key "@type" and the actual value under "value".
        typedElement.put("@type", "java.lang.Long");
        typedElement.put("value", Long.valueOf(123L));

        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[] { typedElement, Long.valueOf(456L) });

        TestResolver resolver = new TestResolver(new IdentityConverter());

        ArrayFactory<Long[]> factory = new ArrayFactory<>(Long[].class);
        Object result = factory.newInstance(Long[].class, jObj, resolver);

        assertNotNull(result);
        assertTrue(result instanceof Long[]);
        Long[] array = (Long[]) result;
        assertEquals(Long.valueOf(123L), array[0]); // extracted from the JsonObject
        assertEquals(Long.valueOf(456L), array[1]); // plain value
    }
}
