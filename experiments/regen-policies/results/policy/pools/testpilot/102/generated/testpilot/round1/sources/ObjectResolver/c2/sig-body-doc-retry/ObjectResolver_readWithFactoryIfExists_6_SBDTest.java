package com.cedarsoftware.io;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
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
     * method and supplies mocked {@link ReadOptions}, {@link ReferenceTracker}
     * and {@link Converter} instances.
     */
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;
        private final Converter converter;

        public TestResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);               // ObjectResolver requires all three arguments
            this.readOptions = ro;
            this.referenceTracker = rt;
            this.converter = c;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public Converter getConverter() {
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

        // Mock ReferenceTracker – not used in this particular test.
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);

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
        TestResolver resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);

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
