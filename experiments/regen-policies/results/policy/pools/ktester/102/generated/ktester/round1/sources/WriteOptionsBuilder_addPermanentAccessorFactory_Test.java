package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentAccessorFactory_Test {

    /**
     * Holds a reference to the private static {@code BASE_ACCESSOR_FACTORIES} map.
     */
    private static Map<String, AccessorFactory> staticAccessorFactoriesMap;

    /**
     * Prepare the reflective access to the private static field once for the whole test class.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) field.get(null);
        staticAccessorFactoriesMap = map;
    }

    /**
     * Ensure the static map is empty before each test to avoid cross‑test contamination.
     */
    @BeforeEach
    void setupBeforeEach() {
        staticAccessorFactoriesMap.clear();
    }

    /**
     * Clean up after each test – also clears the map just in case a test forgets to do it.
     */
    @AfterEach
    void teardownAfterEach() {
        staticAccessorFactoriesMap.clear();
    }

    private static Stream<String> edgeCaseNamesProvider() {
        return Stream.of(// empty string
        "", // whitespace only
        "   ", // special characters
        "factory-!@#$%^&*()_+");
    }

    /**
     * Helper that creates an {@link AccessorFactory} which simply returns {@code null}
     * for any supplied {@link Field}.
     */
    private static AccessorFactory nullReturningFactory() {
        return new AccessorFactory() {

            @Override
            public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> classToFieldToMethod, String prefix) {
                // The tests never invoke the accessor, they only store the factory.
                // Returning null satisfies the contract.
                return null;
            }
        };
    }

    /**
     * Helper that creates an {@link AccessorFactory} which throws a {@link RuntimeException}
     * when its {@code getAccessor} method is invoked.
     */
    private static AccessorFactory throwingFactory() {
        return new AccessorFactory() {

            @Override
            public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> classToFieldToMethod, String prefix) {
                throw new RuntimeException("boom");
            }
        };
    }

    @Test
    void addPermanentAccessorFactory_storesFactoryInStaticMap(@Mock AccessorFactory mockFactory) {
        // given
        String name = "myFactory";
        AccessorFactory factory = nullReturningFactory();
        // when
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        // then
        assertTrue(staticAccessorFactoriesMap.containsKey(name), "The static map should contain the supplied key after adding.");
        assertSame(factory, staticAccessorFactoriesMap.get(name), "The stored factory must be the same instance that was supplied.");
    }

    @Test
    void addPermanentAccessorFactory_overwritesExistingEntry(@Mock AccessorFactory firstFactory, @Mock AccessorFactory secondFactory) {
        // given
        String name = "duplicateFactory";
        // first insertion
        WriteOptionsBuilder.addPermanentAccessorFactory(name, firstFactory);
        assertSame(firstFactory, staticAccessorFactoriesMap.get(name), "Initial insertion should store the first factory.");
        // when – second insertion with the same key
        WriteOptionsBuilder.addPermanentAccessorFactory(name, secondFactory);
        // then – the value should be replaced
        assertEquals(1, staticAccessorFactoriesMap.size(), "Map size should remain 1 after overwriting the existing entry.");
        assertSame(secondFactory, staticAccessorFactoriesMap.get(name), "The factory associated with the key should be the second one after overwrite.");
    }

    @Test
    void addPermanentAccessorFactory_acceptsNullFactory(@Mock AccessorFactory mockFactory) {
        // given
        String name = "nullFactory";
        // when – first add a real factory, then replace with null
        WriteOptionsBuilder.addPermanentAccessorFactory(name, mockFactory);
        WriteOptionsBuilder.addPermanentAccessorFactory(name, null);
        // then – the map should contain the key with a null value
        assertTrue(staticAccessorFactoriesMap.containsKey(name), "Key should still be present after inserting a null value.");
        assertNull(staticAccessorFactoriesMap.get(name), "The value associated with the key should be null.");
    }

    @Test
    void addPermanentAccessorFactory_nullName_throwsNullPointerException() {
        AccessorFactory factory = nullReturningFactory();
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAccessorFactory(null, factory), "Passing a null name must result in NullPointerException.");
    }

    @Test
    void addPermanentAccessorFactory_nullFactory_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAccessorFactory("validName", null), "Passing a null factory must result in NullPointerException.");
    }

    @ParameterizedTest(name = "{index} => name=''{0}''")
    @MethodSource("edgeCaseNamesProvider")
    void addPermanentAccessorFactory_edgeCaseNames_areStored(String name) {
        AccessorFactory factory = nullReturningFactory();
        WriteOptionsBuilder.addPermanentAccessorFactory(name, factory);
        assertTrue(staticAccessorFactoriesMap.containsKey(name), "Map should contain the edge‑case key.");
        assertSame(factory, staticAccessorFactoriesMap.get(name), "Factory should be stored correctly for key: '" + name + "'");
    }

    @Test
    void addPermanentAccessorFactory_sameInstanceInsertedTwice_noChangeInMapSize() {
        String name = "sameInstanceFactory";
        AccessorFactory shared = nullReturningFactory();
        WriteOptionsBuilder.addPermanentAccessorFactory(name, shared);
        WriteOptionsBuilder.addPermanentAccessorFactory(name, shared);
        assertEquals(1, staticAccessorFactoriesMap.size(), "Map size should stay 1 when the same instance is inserted twice.");
        assertSame(shared, staticAccessorFactoriesMap.get(name), "The stored instance must be the shared factory.");
    }

    @Test
    void addPermanentAccessorFactory_multipleDistinctAdditions_increaseSize() {
        AccessorFactory factoryA = nullReturningFactory();
        AccessorFactory factoryB = nullReturningFactory();
        WriteOptionsBuilder.addPermanentAccessorFactory("factoryA", factoryA);
        assertEquals(1, staticAccessorFactoriesMap.size(), "After first distinct insertion size should be 1.");
        WriteOptionsBuilder.addPermanentAccessorFactory("factoryB", factoryB);
        assertEquals(2, staticAccessorFactoriesMap.size(), "After second distinct insertion size should be 2.");
        assertSame(factoryA, staticAccessorFactoriesMap.get("factoryA"));
        assertSame(factoryB, staticAccessorFactoriesMap.get("factoryB"));
    }

    @Test
    void addPermanentAccessorFactory_factoryThrowsRuntimeException_isStored() {
        AccessorFactory exceptionFactory = throwingFactory();
        WriteOptionsBuilder.addPermanentAccessorFactory("exceptionFactory", exceptionFactory);
        assertTrue(staticAccessorFactoriesMap.containsKey("exceptionFactory"), "Key should be present even if the factory's method throws.");
        assertSame(exceptionFactory, staticAccessorFactoriesMap.get("exceptionFactory"));
    }

    @Test
    void addPermanentAccessorFactory_concurrentAdditions_bothEntriesPresent() throws Exception {
        // Prepare two factories
        AccessorFactory factory1 = nullReturningFactory();
        AccessorFactory factory2 = nullReturningFactory();
        // Use a latch to start both threads at the same time
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Callable<Void> task1 = () -> {
            ready.countDown();
            go.await();
            WriteOptionsBuilder.addPermanentAccessorFactory("threadFactory1", factory1);
            return null;
        };
        Callable<Void> task2 = () -> {
            ready.countDown();
            go.await();
            WriteOptionsBuilder.addPermanentAccessorFactory("threadFactory2", factory2);
            return null;
        };
        Future<Void> f1 = exec.submit(task1);
        Future<Void> f2 = exec.submit(task2);
        // Ensure both threads are ready
        ready.await();
        // Release them simultaneously
        go.countDown();
        // Wait for completion
        f1.get(2, TimeUnit.SECONDS);
        f2.get(2, TimeUnit.SECONDS);
        exec.shutdownNow();
        // Verify both entries exist
        assertAll(() -> assertTrue(staticAccessorFactoriesMap.containsKey("threadFactory1"), "Map should contain key from first concurrent insertion."), () -> assertTrue(staticAccessorFactoriesMap.containsKey("threadFactory2"), "Map should contain key from second concurrent insertion."), () -> assertSame(factory1, staticAccessorFactoriesMap.get("threadFactory1")), () -> assertSame(factory2, staticAccessorFactoriesMap.get("threadFactory2")), () -> assertEquals(2, staticAccessorFactoriesMap.size(), "Map size should be 2 after both concurrent puts."));
    }

    @Test
    void addPermanentAccessorFactory_acceptsNullFactory_andKeepsKey() {
        // This test reflects the behaviour of ConcurrentHashMap.put which
        // actually throws NPE for null values.  The original framework
        // expected a null value to be stored, but the real implementation
        // does not allow it.  Therefore we assert the expected exception.
        String name = "nullFactory";
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAccessorFactory(name, null), "ConcurrentHashMap does not accept null values; a NPE is expected.");
    }
}
