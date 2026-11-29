package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Type;

/**
 * Tests the protected {@code readWithFactoryIfExists} method of {@link ObjectResolver}.
 * The test verifies the simple‑type‑conversion path when a {@link JsonObject}
 * contains a primitive value that can be converted to the inferred target type.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SBDTest {

    /**
     * A thin subclass that exposes the protected {@code readWithFactoryIfExists}
     * method and supplies mocked {@link ReadOptions} and {@link Converter}
     * instances.
     */
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final Converter converter;

        TestResolver(ReadOptions ro, Converter c) {
            this.readOptions = ro;
            this.converter = c;
        }

        @Override
        protected ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        protected Converter getConverter() {
            return converter;
        }

        /** expose the protected method for testing */
        Object callReadWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // ----- arrange ---------------------------------------------------------
        // Mock ReadOptions – no custom factories or readers, and never skip.
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(mockReadOptions.isNotCustomReaderClass(Mockito.any()))
               .thenReturn(false);
        Mockito.when(mockReadOptions.getClassFactory(Mockito.any()))
               .thenReturn(null);
        Mockito.when(mockReadOptions.getCustomReader(Mockito.any()))
               .thenReturn(null);

        // Mock Converter – support simple conversion Integer -> String.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.isSimpleTypeConversionSupported(Integer.class, String.class))
               .thenReturn(true);
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(String.class)))
               .thenReturn("123");

        // Build a JsonObject that wraps the primitive Integer value.
        JsonObject jsonObj = new JsonObject();
        jsonObj.setValue(123);               // the raw JSON primitive
        jsonObj.setType(Integer.class);      // the type as read from JSON

        // The inferred target type for the conversion.
        Type inferred = String.class;

        // Create the resolver under test.
        TestResolver resolver = new TestResolver(mockReadOptions, mockConverter);

        // ----- act -------------------------------------------------------------
        Object result = resolver.callReadWithFactoryIfExists(jsonObj, inferred);

        // ----- assert ----------------------------------------------------------
        assertThat("Result should be the converted String", result, is("123"));
        // Verify that the converter was asked to perform the conversion.
        Mockito.verify(mockConverter).convert(123, String.class);
        // Ensure no custom factory or reader was consulted.
        Mockito.verify(mockReadOptions, Mockito.never()).getClassFactory(Mockito.any());
        Mockito.verify(mockReadOptions, Mockito.never()).getCustomReader(Mockito.any());
    }
}
