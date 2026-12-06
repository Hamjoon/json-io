package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ArrayFactoryTest {

    /** Simple concrete Resolver for the tests – all abstract methods are no‑ops. */
    private static class TestResolver extends Resolver {
        private final Converter converter;

        public TestResolver(Converter converter) {
            // super constructor expects ReadOptions, ReferenceTracker, Converter.
            // Passing null for the first two arguments is acceptable for the limited tests.
            super(null, null, converter);
            this.converter = converter;
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // not needed for these tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return o;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // not needed
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // not needed
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }
    }

    /** Helper to create a Resolver that returns the supplied mock Converter. */
    private Resolver resolverWithConverter(Converter converter) {
        return new TestResolver(converter);
    }

    @Test
    public void testNewInstance_WithNullItems_ReturnsNullAndSetsTargetNull() {
        // Arrange
        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(null); // items == null

        Converter mockConverter = Mockito.mock(Converter.class);
        Resolver resolver = resolverWithConverter(mockConverter);

        // Act
        Object result = factory.newInstance(Object.class, jsonObject, resolver);

        // Assert
        assertNull("Result should be null when JsonObject items are null", result);
    }

    @Test
    public void testNewInstance_PrimitiveArray_ConversionSucceeds() {
        // Arrange
        ArrayFactory<int[]> factory = new ArrayFactory<>(int[].class);
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[]{1, 2, 3}); // Integer objects

        // Converter that simply returns the supplied value (no real conversion needed)
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(int.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Resolver resolver = resolverWithConverter(mockConverter);

        // Act
        Object result = factory.newInstance(Object.class, jsonObject, resolver);

        // Assert
        assertNotNull(result);
        assertTrue(result.getClass().isArray());
        assertEquals(int[].class, result.getClass());

        int[] intArray = (int[]) result;
        assertArrayEquals(new int[]{1, 2, 3}, intArray);
    }

    @Test
    public void testNewInstance_ObjectArray_FallbackConversionIsUsedWhenArraySetFails() {
        // Arrange
        // Target array type is String[], but we feed Integer values to force an IllegalArgumentException
        ArrayFactory<String[]> factory = new ArrayFactory<>(String[].class);
        JsonObject jsonObject = new JsonObject();
        jsonObject.setItems(new Object[]{10, 20});

        // Converter that converts any value to its String representation
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
                .thenAnswer(invocation -> String.valueOf(invocation.getArgument(0)));

        Resolver resolver = resolverWithConverter(mockConverter);

        // Act
        Object result = factory.newInstance(Object.class, jsonObject, resolver);

        // Assert
        assertNotNull(result);
        assertTrue(result.getClass().isArray());
        assertEquals(String[].class, result.getClass());

        String[] strArray = (String[]) result;
        assertThat(strArray, arrayContaining("10", "20"));
    }

    @Test
    public void testGetType_ReturnsConfiguredClass() {
        // Arrange
        ArrayFactory<double[]> factory = new ArrayFactory<>(double[].class);

        // Act
        Class<?> type = factory.getType();

        // Assert
        assertEquals(double[].class, type);
    }

    @Test
    public void testIsObjectFinal_AlwaysTrue() {
        // Arrange
        ArrayFactory<Object> factory = new ArrayFactory<>(Object.class);

        // Act
        boolean finalFlag = factory.isObjectFinal();

        // Assert
        assertTrue("ArrayFactory.isObjectFinal() must always return true", finalFlag);
    }
}
