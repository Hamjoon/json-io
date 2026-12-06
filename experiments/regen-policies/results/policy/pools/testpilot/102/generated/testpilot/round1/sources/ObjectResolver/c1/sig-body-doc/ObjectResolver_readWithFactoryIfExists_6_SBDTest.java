package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Type;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_readWithFactoryIfExists_6_SBDTest {

    /**
     * Subclass of {@link ObjectResolver} that exposes the protected
     * {@code readWithFactoryIfExists} method and allows injection of mocked
     * {@link ReadOptions} and {@link Converter} instances.
     */
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final Converter converter;

        TestResolver(ReadOptions readOptions, Converter converter) {
            this.readOptions = readOptions;
            this.converter = converter;
        }

        @Override
        protected ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        protected Converter getConverter() {
            return converter;
        }

        public Object invokeReadWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // Arrange ------------------------------------------------------------
        // Mock the collaborators
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        Converter mockConverter = mock(Converter.class);

        // The resolver under test
        TestResolver resolver = new TestResolver(mockReadOptions, mockConverter);

        // Input object and inferred type (String that should become Integer)
        Object input = "123";
        Type inferredType = Integer.class;

        // The raw inferred class is Integer
        Class<?> rawInferred = Integer.class;

        // readOptions must say that Integer is not excluded from custom readers
        when(mockReadOptions.isNotCustomReaderClass(rawInferred)).thenReturn(false);

        // Converter must claim it can convert String -> Integer and perform the conversion
        when(mockConverter.isSimpleTypeConversionSupported(String.class, rawInferred)).thenReturn(true);
        when(mockConverter.convert(input, rawInferred)).thenReturn(123);

        // Act ----------------------------------------------------------------
        Object result = resolver.invokeReadWithFactoryIfExists(input, inferredType);

        // Assert -------------------------------------------------------------
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an Integer", result instanceof Integer);
        assertEquals("Converted value should be 123", 123, result);

        // Verify interactions
        verify(mockReadOptions).isNotCustomReaderClass(rawInferred);
        verify(mockConverter).isSimpleTypeConversionSupported(String.class, rawInferred);
        verify(mockConverter).convert(input, rawInferred);
        verifyNoMoreInteractions(mockReadOptions, mockConverter);
    }
}
