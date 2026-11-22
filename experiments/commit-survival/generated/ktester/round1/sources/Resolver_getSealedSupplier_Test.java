package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import com.cedarsoftware.io.reflect.Injector;
// <-- corrected import
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_getSealedSupplier_Test {

    /**
     * Mocked dependencies required by the {@code Resolver} constructor.
     */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    /**
     * Instance of the concrete test resolver.
     */
    private Resolver testResolver;

    /**
     * Minimal concrete implementation of {@link Resolver} for testing purposes.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // -----------------------------------------------------------------
        // Trivial implementations of all abstract members – they are never
        // exercised by the tests for {@code getSealedSupplier()}.
        // -----------------------------------------------------------------
        @Override
        public void assignField(final JsonObject jsonObj, final Injector injector, final Object rhs) {
            // no‑op
        }

        @Override
        protected Object readWithFactoryIfExists(final Object o, final Class<?> compType) {
            return null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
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
        public void traverseFields(final JsonObject jsonObj) {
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
        public void traverseSpecificType(JsonObject jsonObj) {
            // no‑op
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete resolver with mocked collaborators.
        testResolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the resolver reference to aid garbage collection.
        testResolver = null;
    }

    @Test
    void getSealedSupplier_ShouldReturnNonNullInstance() {
        // Act
        SealedSupplier supplier = testResolver.getSealedSupplier();
        // Assert
        assertNotNull(supplier, "The sealed supplier should never be null.");
    }

    @Test
    void getSealedSupplier_ShouldReturnSameInstanceOnSubsequentCalls() {
        // Act
        SealedSupplier firstCall = testResolver.getSealedSupplier();
        SealedSupplier secondCall = testResolver.getSealedSupplier();
        // Assert
        assertSame(firstCall, secondCall, "Multiple invocations of getSealedSupplier() must return the same instance.");
    }

    @Test
    void getSealedSupplier_ReflectionSetFieldToNull_ShouldReturnNull() throws Exception {
        // Arrange: set the private field `sealedSupplier` to null via reflection.
        Field field = Resolver.class.getDeclaredField("sealedSupplier");
        field.setAccessible(true);
        field.set(testResolver, null);
        // Act
        SealedSupplier result = testResolver.getSealedSupplier();
        // Assert
        assertNull(result, "When the sealedSupplier field is set to null via reflection, the getter should return null.");
    }

    @Test
    void getSealedSupplier_ReflectionReplaceWithCustomInstance_ShouldReturnCustom() throws Exception {
        // Arrange: create a mock/custom SealedSupplier and inject it.
        SealedSupplier customSupplier = mock(SealedSupplier.class);
        Field field = Resolver.class.getDeclaredField("sealedSupplier");
        field.setAccessible(true);
        field.set(testResolver, customSupplier);
        // Act
        SealedSupplier result = testResolver.getSealedSupplier();
        // Assert
        assertSame(customSupplier, result, "The getter should return the custom SealedSupplier instance that was injected via reflection.");
    }

    @Test
    void getSealedSupplier_DifferentResolverInstances_ShouldReturnDistinctSuppliers() {
        // Arrange: create two independent resolver instances.
        Resolver resolver1 = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        Resolver resolver2 = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        // Act
        SealedSupplier supplier1 = resolver1.getSealedSupplier();
        SealedSupplier supplier2 = resolver2.getSealedSupplier();
        // Assert
        assertNotSame(supplier1, supplier2, "Each Resolver instance should hold its own SealedSupplier; references must differ.");
    }

    @Test
    void getSealedSupplier_ConcurrentCalls_ShouldReturnIdenticalReference() throws Exception {
        final int THREAD_COUNT = 20;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            // Submit concurrent tasks that call getSealedSupplier().
            List<Callable<SealedSupplier>> tasks = Collections.nCopies(THREAD_COUNT, () -> testResolver.getSealedSupplier());
            List<Future<SealedSupplier>> futures = executor.invokeAll(tasks);
            // Collect results.
            List<SealedSupplier> results = new ArrayList<>();
            for (Future<SealedSupplier> f : futures) {
                results.add(f.get());
            }
            // All references must be identical to the first one.
            SealedSupplier first = results.get(0);
            for (SealedSupplier s : results) {
                assertSame(first, s, "All concurrent calls must return the same SealedSupplier instance.");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void getSealedSupplier_ShouldNotModifyInternalStack() throws Exception {
        // Access the protected `stack` field via reflection.
        Field stackField = Resolver.class.getDeclaredField("stack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<JsonObject> stack = (Deque<JsonObject>) stackField.get(testResolver);
        int sizeBefore = stack.size();
        // Act
        testResolver.getSealedSupplier();
        int sizeAfter = stack.size();
        // Assert
        assertEquals(sizeBefore, sizeAfter, "Calling getSealedSupplier() must not alter the internal stack size.");
    }

    @Test
    void getSealedSupplier_ShouldReturnExactSealedSupplierClass() {
        // Act
        SealedSupplier supplier = testResolver.getSealedSupplier();
        // Assert
        assertEquals(SealedSupplier.class, supplier.getClass(), "The returned object's runtime class must be exactly SealedSupplier (no proxy/subclass).");
    }

    @Test
    void getSealedSupplier_ShouldRemainUnchangedAfterPush() {
        // Arrange: obtain current supplier reference.
        SealedSupplier before = testResolver.getSealedSupplier();
        // Create a dummy JsonObject (mock is sufficient).
        JsonObject dummy = mock(JsonObject.class);
        // Act: invoke another public method.
        testResolver.push(dummy);
        // Retrieve supplier again.
        SealedSupplier after = testResolver.getSealedSupplier();
        // Assert
        assertSame(before, after, "Calling push(JsonObject) must not replace or modify the sealedSupplier reference.");
    }

    @Test
    void getSealedSupplier_OnNullResolverReference_ShouldThrowNPE() {
        // Arrange
        Resolver nullResolver = null;
        // Act & Assert
        assertThrows(NullPointerException.class, () -> nullResolver.getSealedSupplier(), "Invoking getSealedSupplier() on a null reference must throw NullPointerException.");
    }
}
