package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Type;

/**
 * Tests the protected {@code readWithFactoryIfExists} method of {@link ObjectResolver}.
 * The test verifies the simple‑type‑conversion path when the input object is not a {@link JsonObject}
 * and a suitable {@link Converter} is available.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SBTest {

    /**
     * Subclass that makes the protected method public for testing and injects mocked
     * {@link ReadOptions}, {@link ReferenceTracker} and {@link Converter} instances.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;
        private final Converter converter;

        TestableObjectResolver(ReadOptions readOptions,
                               ReferenceTracker referenceTracker,
                               Converter converter) {
            super(readOptions, referenceTracker, converter);
            this.readOptions = readOptions;
            this.referenceTracker = referenceTracker;
            this.converter = converter;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }

        /** Exposes the protected method for the test. */
        public Object callReadWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // --- Arrange ---------------------------------------------------------
        // Mock ReadOptions: no custom readers, no class factories, and never skip a class.
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(mockReadOptions.isNotCustomReaderClass(Mockito.any(Class.class)))
               .thenReturn(false);
        Mockito.when(mockReadOptions.getClassFactory(Mockito.any(Class.class)))
               .thenReturn(null);
        Mockito.when(mockReadOptions.getCustomReader(Mockito.any(Class.class)))
               .thenReturn(null);

        // Mock ReferenceTracker (not used in this particular path but required by the constructor).
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);

        // Mock Converter: support simple conversion from String to Integer.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.isSimpleTypeConversionSupported(String.class, Integer.class))
               .thenReturn(true);
        Mockito.when(mockConverter.convert("123", Integer.class))
               .thenReturn(Integer.valueOf(123));

        // Create the resolver under test.
        TestableObjectResolver resolver = new TestableObjectResolver(
                mockReadOptions,
                mockReferenceTracker,
                mockConverter
        );

        // Input: a plain String that should be converted to Integer.
        Object input = "123";
        Type inferredType = Integer.class; // the target type we expect.

        // --- Act -------------------------------------------------------------
        Object result = resolver.callReadWithFactoryIfExists(input, inferredType);

        // --- Assert ----------------------------------------------------------
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be an Integer", result instanceof Integer);
        assertEquals("Converted value should be 123", Integer.valueOf(123), result);
    }
}
