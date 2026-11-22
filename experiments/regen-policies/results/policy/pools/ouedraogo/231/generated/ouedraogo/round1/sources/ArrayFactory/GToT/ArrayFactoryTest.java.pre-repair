package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ArrayFactoryTest {

    /** -----------------------------------------------------------------
     *  Helper resolver used in the tests.  It supplies the (mocked) Converter
     *  that the ArrayFactory relies on.  All abstract methods are given no‑op
     *  implementations because they are not exercised by the tests.
     *  ----------------------------------------------------------------- */
    private static class TestResolver extends Resolver {
        private final Converter converter;

        TestResolver(Converter converter) {
            super(new ReadOptions(), new ReferenceTracker(), converter);
            this.converter = converter;
        }

        @Override public void traverseFields(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return o;
        }

        @Override protected void traverseCollection(JsonObject jsonObj) { /* no‑op */ }

        @Override protected void traverseArray(JsonObject jsonObj) { /* no‑op */ }

        @Override protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }
    }

    /** -----------------------------------------------------------------
     *  1.  Verify that getType() returns the exact Class supplied to the factory.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetType() {
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        assertEquals(String[].class, factory.getType());
    }

    /** -----------------------------------------------------------------
     *  2.  isObjectFinal() is defined to always return true.
     *  ----------------------------------------------------------------- */
    @Test
    public void testIsObjectFinal() {
        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        assertTrue(factory.isObjectFinal());
    }

    /** -----------------------------------------------------------------
     *  3.  newInstance() must return null when the JsonObject contains no items.
     *  ----------------------------------------------------------------- */
    @Test
    public void testNewInstance_NullItems() {
        Converter dummyConverter = new Converter();               // real converter – not used
        Resolver resolver = new TestResolver(dummyConverter);

        JsonObject jObj = new JsonObject();                       // items == null by default
        ArrayFactory<Object[]> factory = new ArrayFactory<>(Object[].class);

        Object result = factory.newInstance(Object[].class, jObj, resolver);
        assertNull(result);
    }

    /** -----------------------------------------------------------------
     *  4.  Primitive array handling – int[] with numeric values.
     *  ----------------------------------------------------------------- */
    @Test
    public void testNewInstance_PrimitiveIntArray() {
        Converter converter = new Converter();                    // identity converter works for primitives
        Resolver resolver = new TestResolver(converter);

        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{1, 2, 3});                     // Integer values

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        int[] result = (int[]) factory.newInstance(int[].class, jObj, resolver);

        assertArrayEquals(new int[]{1, 2, 3}, result);
    }

    /** -----------------------------------------------------------------
     *  5.  Object array with conversion – String values converted to Integer.
     *  ----------------------------------------------------------------- */
    @Test
    @SuppressWarnings("unchecked")
    public void testNewInstance_ObjectArray_WithConversion() {
        // Mock the Converter so that it converts a String to Integer.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("10"), Mockito.eq(Integer.class)))
               .thenReturn(10);
        Mockito.when(mockConverter.convert(Mockito.eq("20"), Mockito.eq(Integer.class)))
               .thenReturn(20);

        Resolver resolver = new TestResolver(mockConverter);

        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{"10", "20"});                 // String values

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = (Integer[]) factory.newInstance(Integer[].class, jObj, resolver);

        assertThat(result, arrayContaining(10, 20));
        // Verify that the converter was actually invoked.
        Mockito.verify(mockConverter).convert("10", Integer.class);
        Mockito.verify(mockConverter).convert("20", Integer.class);
    }

    /** -----------------------------------------------------------------
     *  6.  JsonObject element handling – a JsonObject that carries its own value.
     *  ----------------------------------------------------------------- */
    @Test
    @SuppressWarnings("unchecked")
    public void testNewInstance_JsonObjectElement() {
        // Converter will be asked to convert the inner value ("42") to Integer.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("42"), Mockito.eq(Integer.class)))
               .thenReturn(42);

        Resolver resolver = new TestResolver(mockConverter);

        // Build a JsonObject that represents a value.
        JsonObject inner = new JsonObject();
        inner.setValue("42");                     // makes hasValue() true and getValue() -> "42"

        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{inner});       // array contains one JsonObject

        ArrayFactory<Integer[]> factory = new ArrayFactory<>(Integer[].class);
        Integer[] result = (Integer[]) factory.newInstance(Integer[].class, jObj, resolver);

        assertArrayEquals(new Integer[]{42}, result);
        Mockito.verify(mockConverter).convert("42", Integer.class);
    }

    /** -----------------------------------------------------------------
     *  7.  Exception‑fallback path – Array.set throws, the code retries with
     *      converter.convert().  We provoke the exception by feeding a String
     *      into an int[] and make the mock converter turn the String into an
     *      Integer.
     *  ----------------------------------------------------------------- */
    @Test
    public void testNewInstance_FallbackWhenArraySetFails() {
        // Mock converter to turn the String into an Integer (which can be stored in int[]).
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq("7"), Mockito.eq(int.class)))
               .thenReturn(7);                     // autoboxed int works for the fallback

        Resolver resolver = new TestResolver(mockConverter);

        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{"7"});          // String that cannot be stored directly in int[]

        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        int[] result = (int[]) factory.newInstance(int[].class, jObj, resolver);

        assertArrayEquals(new int[]{7}, result);
        // The first Array.set throws IllegalArgumentException, the fallback uses converter.
        Mockito.verify(mockConverter).convert("7", int.class);
    }

    /** -----------------------------------------------------------------
     *  8.  Null element inside the items array – should be kept as null in the
     *      resulting object array.
     *  ----------------------------------------------------------------- */
    @Test
    @SuppressWarnings("unchecked")
    public void testNewInstance_ArrayWithNullElements() {
        Converter converter = new Converter();       // identity converter
        Resolver resolver = new TestResolver(converter);

        JsonObject jObj = new JsonObject();
        jObj.setItems(new Object[]{null, "hello", null});

        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        String[] result = (String[]) factory.newInstance(String[].class, jObj, resolver);

        assertArrayEquals(new String[]{null, "hello", null}, result);
    }
}
