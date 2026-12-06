package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_getConverter_Test {

    /**
     * Mocked dependencies required by the {@code Resolver} constructor.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * Instance of the concrete test resolver.
     */
    private Resolver resolverUnderTest;

    /**
     * Minimal concrete subclass of {@link Resolver}. All abstract methods are
     * implemented with no‑op behaviour because the tests only need the
     * constructor and the {@code getConverter()} method.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
            // no‑op
        }

        @Override
        public <T> T toJavaObjects(JsonObject rootObj, java.lang.reflect.Type rootType) {
            return null;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        /**
         * Expose protected {@code cleanup()} for testing via reflection.
         */
        public void invokeCleanup() {
            cleanup();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the @Mock fields automatically.
        resolverUnderTest = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        clearInvocations(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @Test
    @DisplayName("Resolver#getConverter() returns the Converter supplied at construction")
    void testGetConverterReturnsSuppliedInstance() {
        Converter returned = resolverUnderTest.getConverter();
        assertSame(mockConverter, returned, "The converter returned by getConverter() should be the exact instance supplied to the constructor");
    }

    @Test
    @DisplayName("Resolver#getConverter() never returns null when constructed with a non‑null Converter")
    void testGetConverterIsNotNull() {
        Converter returned = resolverUnderTest.getConverter();
        assertNotNull(returned, "getConverter() must not return null for a properly constructed Resolver");
    }

    @Test
    @DisplayName("Converter reference remains unchanged after invoking other Resolver methods")
    void testConverterUnchangedAfterOtherMethodCalls() {
        JsonObject dummy = mock(JsonObject.class);
        resolverUnderTest.push(dummy);
        // cleanup() is protected; use the public wrapper defined in TestResolver.
        ((TestResolver) resolverUnderTest).invokeCleanup();
        assertSame(mockConverter, resolverUnderTest.getConverter(), "Converter reference must stay identical after other method calls");
    }

    @Test
    @DisplayName("Resolver#getConverter() returns null when constructed with a null Converter")
    void testGetConverterWithNullConverter() {
        Resolver resolverWithNull = new TestResolver(mockReadOptions, mockReferenceTracker, null);
        assertNull(resolverWithNull.getConverter(), "When the Resolver is constructed with a null Converter, getConverter() should return null");
    }

    @Test
    @DisplayName("Different Resolver instances hold distinct Converter references")
    void testDistinctConverterInstancesPerResolver() {
        Converter converterA = mock(Converter.class);
        Converter converterB = mock(Converter.class);
        Resolver resolverA = new TestResolver(mockReadOptions, mockReferenceTracker, converterA);
        Resolver resolverB = new TestResolver(mockReadOptions, mockReferenceTracker, converterB);
        assertSame(converterA, resolverA.getConverter(), "Resolver A should return its own Converter instance");
        assertSame(converterB, resolverB.getConverter(), "Resolver B should return its own Converter instance");
        assertNotSame(resolverA.getConverter(), resolverB.getConverter(), "Converters of two distinct Resolver instances must not be the same");
    }

    @Test
    @DisplayName("Resolver#getConverter() returns the exact proxy instance supplied")
    void testGetConverterWithProxyInstance() {
        // Create a dynamic proxy that implements Converter.
        Converter proxyConverter = (Converter) java.lang.reflect.Proxy.newProxyInstance(Converter.class.getClassLoader(), new Class<?>[] { Converter.class }, (proxy, method, args) -> {
            if (method.getReturnType().isPrimitive()) {
                Class<?> rt = method.getReturnType();
                if (rt == boolean.class)
                    return false;
                if (rt == byte.class)
                    return (byte) 0;
                if (rt == short.class)
                    return (short) 0;
                if (rt == int.class)
                    return 0;
                if (rt == long.class)
                    return 0L;
                if (rt == float.class)
                    return 0f;
                if (rt == double.class)
                    return 0d;
                if (rt == char.class)
                    return '\0';
            }
            return null;
        });
        Resolver resolverWithProxy = new TestResolver(mockReadOptions, mockReferenceTracker, proxyConverter);
        assertSame(proxyConverter, resolverWithProxy.getConverter(), "The proxy Converter supplied to the constructor must be returned unchanged");
    }

    @Test
    @DisplayName("Multiple successive calls to getConverter() return the identical reference")
    void testIdempotentMultipleCalls() {
        for (int i = 0; i < 5; i++) {
            assertSame(mockConverter, resolverUnderTest.getConverter(), "Each call to getConverter() must return the same instance");
        }
    }

    @Test
    @DisplayName("Concurrent access to getConverter() yields the same instance without race conditions")
    void testConcurrentAccessSafety() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Callable<Converter>> tasks = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add(() -> resolverUnderTest.getConverter());
        }
        List<Future<Converter>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        for (Future<Converter> future : futures) {
            assertSame(mockConverter, future.get(), "All concurrent calls must receive the exact same Converter instance");
        }
    }

    @Test
    @DisplayName("Resolver#getConverter() returns the exact mock instance supplied")
    void testGetConverterWithMockInstance() {
        // Use a Mockito mock instead of a dynamic proxy because Converter is a concrete class,
        // not an interface. The mock still behaves as a distinct instance.
        Converter mockProxyConverter = mock(Converter.class);
        Resolver resolverWithMock = new TestResolver(mockReadOptions, mockReferenceTracker, mockProxyConverter);
        assertSame(mockProxyConverter, resolverWithMock.getConverter(), "The mock Converter supplied to the constructor must be returned unchanged");
    }
}
