package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.concurrent.*;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class JsonReader_getResolver_Test {

    /**
     * The JsonReader instance under test.
     */
    private JsonReader reader;

    /**
     * Mocked ReadOptions used to drive the resolver selection logic.
     */
    @Mock
    private ReadOptions mockReadOptions;

    /**
     * Auto‑closeable resource for Mockito annotations.
     */
    private AutoCloseable mocks;

    /**
     * Simple custom implementation of {@link Resolver} used for testing.
     */
//     private static class CustomResolver extends Resolver {

        /**
         * The {@code Resolver} base class in json‑io is abstract and requires an
         * implementation of {@code resolve}. For the purposes of these tests we
         * simply return the supplied object unchanged.
         */
//         @Override
//         public Object resolve(Object o, JsonReader reader) {
//             return o;
//         }

        /**
         * {@code Resolver} also requires an implementation of {@code assignField}.
         * The test does not need any field‑assignment logic, so this method is a
         * no‑op.
         */
//         @Override
//         public void assignField(JsonObject jsonObj, Injector injector, Object target) {
//             // No operation needed for the test.
//         }

        /**
         * {@code Resolver} declares {@code traverseArray} as abstract. For the
         * test we provide an empty implementation.
         */
        @Override
        public void traverseArray(JsonObject jsonObj) {
            // No operation needed for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for this test instance.
        mocks = MockitoAnnotations.openMocks(this);
        // The constructor of JsonReader also asks the ReadOptions for converter options.
        // We do not need real converter options for the resolver test, so we return null.
        when(mockReadOptions.getConverterOptions()).thenReturn(null);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the JsonReader if it was created.
        if (reader != null) {
            reader.close();
        }
        // Release Mockito resources.
        if (mocks != null) {
            mocks.close();
        }
    }

    /**
     * Helper that injects a value into the private final {@code resolver} field
     * via reflection.  The field is made accessible and the {@code final}
     * modifier is cleared so the test can set {@code null} or a custom instance.
     */
    private static void setResolverField(JsonReader target, Resolver value) throws Exception {
        Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        // Remove the 'final' modifier (works on most JVMs for test purposes)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(resolverField, resolverField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        resolverField.set(target, value);
    }

    /**
     * When {@link ReadOptions#isReturningJsonObjects()} returns {@code true},
     * the JsonReader must create a {@link MapResolver}.
     */
    @Test
    void getResolverReturnsMapResolverWhenReturningJsonObjectsTrue() {
        // GIVEN
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(true);
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        // WHEN
        reader = new JsonReader(empty, mockReadOptions);
        Resolver resolver = reader.getResolver();
        // THEN
        assertNotNull(resolver, "Resolver should not be null");
        assertTrue(resolver instanceof MapResolver, "Resolver should be an instance of MapResolver when returningJsonObjects is true");
    }

    /**
     * When {@link ReadOptions#isReturningJsonObjects()} returns {@code false},
     * the JsonReader must create an {@link ObjectResolver}.
     */
    @Test
    void getResolverReturnsObjectResolverWhenReturningJsonObjectsFalse() {
        // GIVEN
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(false);
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        // WHEN
        reader = new JsonReader(empty, mockReadOptions);
        Resolver resolver = reader.getResolver();
        // THEN
        assertNotNull(resolver, "Resolver should not be null");
        assertTrue(resolver instanceof ObjectResolver, "Resolver should be an instance of ObjectResolver when returningJsonObjects is false");
    }

    /**
     * Group: Resolver field null handling.
     *
     * <p>When a {@code JsonReader} instance is created (using the normal constructor)
     * and the internal {@code resolver} field is forcibly set to {@code null},
     * {@link JsonReader#getResolver()} must return {@code null}.</p>
     */
    @Test
    void resolverFieldNullHandling() throws Exception {
        // GIVEN – a normal JsonReader (resolver will be non‑null initially)
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(false);
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        reader = new JsonReader(empty, mockReadOptions);
        // WHEN – force the private final field to null
        setResolverField(reader, null);
        Resolver result = reader.getResolver();
        // THEN – null is returned
        assertNull(result, "getResolver() should return null when the internal resolver field is null");
    }

    /**
     * Group: Resolver field non‑null handling.
     *
     * <p>Ensures that a freshly constructed {@code JsonReader} always returns a
     * non‑null {@link Resolver} instance.</p>
     */
    @Test
    void resolverFieldNonNullHandling() {
        // GIVEN
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(true);
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        reader = new JsonReader(empty, mockReadOptions);
        // WHEN
        Resolver resolver = reader.getResolver();
        // THEN
        assertNotNull(resolver, "Resolver should be non‑null for a normally constructed JsonReader");
    }

    /**
     * Group: Resolver instance identity.
     *
     * <p>Inject a custom resolver instance via reflection and verify that the
     * same object reference is returned by {@code getResolver()}.</p>
     */
    @Test
    void resolverInstanceIdentity() throws Exception {
        // GIVEN – create a JsonReader with any options
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(false);
        reader = new JsonReader(new ByteArrayInputStream(new byte[0]), mockReadOptions);
        // Create a custom resolver instance
        Resolver custom = new CustomResolver();
        // Inject it into the private field
        setResolverField(reader, custom);
        // WHEN
        Resolver returned = reader.getResolver();
        // THEN – the exact same instance must be returned
        assertSame(custom, returned, "getResolver() must return the exact same Resolver instance supplied to the constructor (or injected)");
    }

    /**
     * Group: Custom Resolver implementation.
     *
     * <p>Defines a user‑provided {@link Resolver} implementation and checks that
     * {@code getResolver()} returns an object of that custom type.</p>
     */
    @Test
    void customResolverImplementation() throws Exception {
        // GIVEN – normal construction
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(true);
        reader = new JsonReader(new ByteArrayInputStream(new byte[0]), mockReadOptions);
        // Inject a custom resolver
        CustomResolver custom = new CustomResolver();
        setResolverField(reader, custom);
        // WHEN
        Resolver result = reader.getResolver();
        // THEN
        assertTrue(result instanceof CustomResolver, "Resolver should be an instance of the custom implementation injected for the test");
    }

    /**
     * Group: Resolver immutability after construction.
     *
     * <p>Even if the external reference used to construct the {@code JsonReader}
     * is later changed, the internal resolver must remain unchanged because the
     * field is {@code final}.</p>
     */
    @Test
    void resolverImmutabilityAfterConstruction() throws Exception {
        // GIVEN – create a custom resolver and inject it
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(false);
        reader = new JsonReader(new ByteArrayInputStream(new byte[0]), mockReadOptions);
        CustomResolver original = new CustomResolver();
        setResolverField(reader, original);
        // External reference is now changed to point to a different resolver
        // not used further
        CustomResolver external = new CustomResolver();
        // WHEN
        Resolver after = reader.getResolver();
        // THEN
        assertSame(original, after, "The resolver inside JsonReader must remain the original instance despite external reference changes");
    }

    /**
     * Group: Concurrent access to {@code getResolver()}.
     *
     * <p>Spawns multiple threads that call {@code getResolver()} concurrently and
     * verifies that each call returns the same instance without race conditions.</p>
     */
    @Test
    void concurrentAccessToGetResolver() throws Exception {
        // GIVEN – a JsonReader with a known resolver
        when(mockReadOptions.isReturningJsonObjects()).thenReturn(true);
        reader = new JsonReader(new ByteArrayInputStream(new byte[0]), mockReadOptions);
        // capture the resolver after construction
        Resolver expected = reader.getResolver();
        // Prepare a thread pool
        int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<Resolver> task = reader::getResolver;
            // Submit many tasks
            List<Future<Resolver>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(task));
            }
            // WHEN – collect results
            for (Future<Resolver> f : futures) {
                Resolver r = f.get(2, TimeUnit.SECONDS);
                // THEN – each result must be the same instance
                assertSame(expected, r, "All concurrent calls to getResolver() must return the identical Resolver instance");
            }
        } finally {
            executor.shutdownNow();
        }
    }
}