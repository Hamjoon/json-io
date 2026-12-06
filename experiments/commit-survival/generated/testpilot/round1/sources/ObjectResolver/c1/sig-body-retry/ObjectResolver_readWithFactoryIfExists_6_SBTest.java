package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.ReferenceTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the early‑exit path of {@link ObjectResolver#readWithFactoryIfExists(Object, Class)} when the
 * {@link ReadOptions#isNotCustomReaderClass(Class)} check returns {@code true}.
 *
 * The method is {@code protected}, therefore a small test‑specific subclass is used to expose it.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SBTest {

    /**
     * A thin wrapper around {@link ObjectResolver} that allows us to inject mock {@link ReadOptions},
     * {@link ReferenceTracker} and {@link Converter} instances and expose the protected
     * {@code readWithFactoryIfExists} method.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final Converter   converter;
        private final ReferenceTracker referenceTracker;

        TestableObjectResolver(ReadOptions readOptions,
                               ReferenceTracker referenceTracker,
                               Converter converter) {
            // Call the superclass constructor with the three required arguments.
            super(readOptions, referenceTracker, converter);
            this.readOptions      = readOptions;
            this.referenceTracker = referenceTracker;
            this.converter        = converter;
        }

        // The original methods are public in the superclass; we must keep the same visibility.
        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }

        /**
         * Public façade for the protected method under test.
         */
        public Object readWithFactoryIfExistsPublic(Object o, Class<?> inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // Arrange --------------------------------------------------------------
        // Mock ReadOptions so that it reports the supplied class as “not a custom reader”.
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(mockReadOptions.isNotCustomReaderClass(String.class)).thenReturn(true);

        // Mock the other collaborators required by ObjectResolver's constructor.
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter        mockConverter        = Mockito.mock(Converter.class);

        // Create the resolver that will use the mocked ReadOptions.
        TestableObjectResolver resolver = new TestableObjectResolver(
                mockReadOptions,
                mockReferenceTracker,
                mockConverter
        );

        // Any non‑null object works because the method will return before inspecting it.
        Object dummyInput = new Object();

        // Act ------------------------------------------------------------------
        Object result = resolver.readWithFactoryIfExistsPublic(dummyInput, String.class);

        // Assert ---------------------------------------------------------------
        // The method should return null because the early‑exit condition is met.
        assertNull("Expected null when class is marked as not having a custom reader", result);

        // Verify that the check was performed exactly once.
        Mockito.verify(mockReadOptions, Mockito.times(1))
               .isNotCustomReaderClass(String.class);
    }
}
