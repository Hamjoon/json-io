package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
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
     * A thin wrapper around {@link ObjectResolver} that allows us to inject a mock {@link ReadOptions}
     * instance and expose the protected {@code readWithFactoryIfExists} method.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        private final ReadOptions readOptions;

        TestableObjectResolver(ReadOptions readOptions) {
            this.readOptions = readOptions;
        }

        @Override
        protected ReadOptions getReadOptions() {
            return readOptions;
        }

        // The original class also calls getConverter() in later branches; they are never reached
        // in this test, but we provide a harmless stub to satisfy the compiler.
        @Override
        protected Converter getConverter() {
            return null;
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

        // Create the resolver that will use the mocked ReadOptions.
        TestableObjectResolver resolver = new TestableObjectResolver(mockReadOptions);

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
