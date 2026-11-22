package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removePermanentAccessorFactory_Test {

    private static final String FACTORY_NAME = "tempFactory";

    private TestAccessorFactory factory;

    /**
     * Simple POJO used by the accessor factory
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Minimal Writer implementation required by the AccessorFactory signature
     */
    static class DummyWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"dummy\"");
        }
    }

    /**
     * AccessorFactory that records whether it has been invoked
     */
    static class TestAccessorFactory implements AccessorFactory {

        boolean called;

        @Override
        public Accessor buildAccessor(Field field, java.util.Map<Class<?>, java.util.Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            called = true;
            // returning null is fine for the purpose of this test
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new TestAccessorFactory();
        // Register a single factory for the simple test that already exists in the template.
        WriteOptionsBuilder.addPermanentAccessorFactory(FACTORY_NAME, factory);
    }

    @AfterEach
    void teardownAfterEach()throws Exception {
        // Remove the factory added in @BeforeEach and clear any extra factories that a test may have added.
        WriteOptionsBuilder.removePermanentAccessorFactory(FACTORY_NAME);
        clearBaseAccessorFactories();
    }

    /**
     * Clears the map – used in @AfterEach to guarantee a clean state.
     */
    private static void clearBaseAccessorFactories() throws Exception {
        getBaseAccessorFactoriesMap().clear();
    }

    /**
     * Adds a factory under the given name (shortcut for the test setup).
     */
    private static void addPermanentFactory(String name, AccessorFactory f) {
        WriteOptionsBuilder.addPermanentAccessorFactory(name, f);
    }

    /**
     * Checks whether a key is present in the map.
     */
    private static boolean mapContainsKey(String key) throws Exception {
        return getBaseAccessorFactoriesMap().containsKey(key);
    }

    private static Stream<Arguments> removalScenarios() {
        return // 1. Remove an existing factory.
        Stream.// 1. Remove an existing factory.
        of(// 2. Remove a non‑existing factory – map stays unchanged (empty).
        Arguments.of("factoryA", List.of("factoryA"), Collections.emptyList()), // 3. Empty string as key.
        Arguments.of("nonExistingFactory", Collections.emptyList(), Collections.emptyList()), // 4. Whitespace‑only key.
        Arguments.of("", List.of(""), Collections.emptyList()), // 5. Multiple factories – remove one, others stay.
        Arguments.of("   ", List.of("   "), Collections.emptyList()), // 6. Three factories – remove first.
        Arguments.of("factoryB", List.of("factoryB", "factoryC"), List.of("factoryC")), // 7. Idempotent removal – remove twice.
        Arguments.of("factoryX", List.of("factoryX", "factoryY", "factoryZ"), List.of("factoryY", "factoryZ")), // 8. Case‑sensitive map – different case should not remove.
        Arguments.of("factoryRepeat", List.of("factoryRepeat"), Collections.emptyList()), Arguments.of("factorycase", List.of("FactoryCase"), List.of("FactoryCase")));
    }

    @Test
    void testRemovePermanentAccessorFactory() {
        // Build options – the permanent factory should be present and therefore invoked.
        WriteOptions opts = new WriteOptionsBuilder().build();
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        // The factory's buildAccessor method should have been called.
        assertTrue(factory.called, "Factory should have been called before removal");
        // Reset the flag and remove the permanent factory.
        factory.called = false;
        WriteOptionsBuilder.removePermanentAccessorFactory(FACTORY_NAME);
        // Build a fresh WriteOptions – the factory must no longer be present.
        WriteOptions optsAfterRemoval = new WriteOptionsBuilder().build();
        List<Accessor> accessorsAfter = optsAfterRemoval.getAccessorsForClass(Example.class);
        // The factory should NOT have been called this time.
        assertFalse(factory.called, "Factory should NOT be called after removal");
    }

    /**
     * Returns the private static {@code BASE_ACCESSOR_FACTORIES} map.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getBaseAccessorFactoriesMap() throws Exception {
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        mapField.setAccessible(true);
        return (Map<String, AccessorFactory>) mapField.get(null);
    }

    @Test
    void testRemovePermanentAccessorFactory_basic() {
        // Build options – the permanent factory should be present and therefore invoked.
        WriteOptions opts = new WriteOptionsBuilder().build();
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        assertTrue(factory.called, "Factory should have been called before removal");
        // Reset the flag and remove the permanent factory.
        factory.called = false;
        WriteOptionsBuilder.removePermanentAccessorFactory(FACTORY_NAME);
        // Build a fresh WriteOptions – the factory must no longer be present.
        WriteOptions optsAfterRemoval = new WriteOptionsBuilder().build();
        optsAfterRemoval.getAccessorsForClass(Example.class);
        assertFalse(factory.called, "Factory should NOT be called after removal");
    }

    @ParameterizedTest(name = "[{index}] remove \"{0}\" from {1}")
    @MethodSource("removalScenarios")
    void testRemovePermanentAccessorFactory_various(String nameToRemove, List<String> factoriesToAdd, List<String> expectedRemaining) throws Exception {
        // Populate the map with the factories required for this scenario.
        for (String n : factoriesToAdd) {
            addPermanentFactory(n, new TestAccessorFactory());
        }
        // Verify pre‑condition.
        for (String n : factoriesToAdd) {
            assertTrue(mapContainsKey(n), "Pre‑condition failed: map should contain key \"" + n + "\"");
        }
        // Act – invoke the method under test.
        WriteOptionsBuilder.removePermanentAccessorFactory(nameToRemove);
        // Assert – expected keys remain, others are gone.
        for (String expected : expectedRemaining) {
            assertTrue(mapContainsKey(expected), "Expected key \"" + expected + "\" to remain after removal of \"" + nameToRemove + "\"");
        }
        // All other keys should be absent.
        Set<String> allAdded = new HashSet<>(factoriesToAdd);
        for (String removedCandidate : allAdded) {
            if (!expectedRemaining.contains(removedCandidate)) {
                assertFalse(mapContainsKey(removedCandidate), "Key \"" + removedCandidate + "\" should have been removed");
            }
        }
    }

    /**
     * --------------------------------------------------------------------- *
     *  Null‑key test – ConcurrentHashMap does not allow null keys, so a
     *  NullPointerException is expected.
     *  ---------------------------------------------------------------------
     */
    @Test
    void testRemovePermanentAccessorFactory_nullKey() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.removePermanentAccessorFactory(null), "Removing a null key should propagate NullPointerException from ConcurrentHashMap");
    }

    /**
     * --------------------------------------------------------------------- *
     *  Concurrency stress test.
     *
     *  We add 100 distinct factories concurrently and simultaneously invoke
     *  removePermanentAccessorFactory on a specific key.  After all threads
     *  complete we verify that the targeted key is gone while the rest remain.
     *  ---------------------------------------------------------------------
     */
    @Test
    void testRemovePermanentAccessorFactory_concurrentAccess() throws Exception {
        final int FACTORY_COUNT = 100;
        final String TARGET = "concurrentFactory";
        ExecutorService executor = Executors.newFixedThreadPool(20);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Callable<Void>> tasks = new ArrayList<>();
        // 1. Tasks that add factories (including the target).
        for (int i = 0; i < FACTORY_COUNT; i++) {
            final String name = (i == 42) ? TARGET : "factory-" + i;
            tasks.add(() -> {
                // wait for the go‑signal
                startLatch.await();
                addPermanentFactory(name, new TestAccessorFactory());
                return null;
            });
        }
        // 2. Tasks that repeatedly attempt to remove the target.
        for (int i = 0; i < 20; i++) {
            tasks.add(() -> {
                startLatch.await();
                WriteOptionsBuilder.removePermanentAccessorFactory(TARGET);
                return null;
            });
        }
        // Submit all tasks.
        List<Future<Void>> futures = new ArrayList<>();
        for (Callable<Void> task : tasks) {
            futures.add(executor.submit(task));
        }
        // Release all threads simultaneously.
        startLatch.countDown();
        // Wait for completion and surface any unexpected exceptions.
        for (Future<Void> f : futures) {
            // will re‑throw if the task failed
            f.get();
        }
        executor.shutdownNow();
        // Verify that the target key is absent and all others are present.
        Map<String, AccessorFactory> map = getBaseAccessorFactoriesMap();
        assertFalse(map.containsKey(TARGET), "Target factory should have been removed");
        assertEquals(FACTORY_COUNT - 1, map.size(), "All other factories should remain (expected size = " + (FACTORY_COUNT - 1) + ")");
        // Spot‑check a few random entries.
        assertTrue(map.containsKey("factory-0"));
        assertTrue(map.containsKey("factory-99"));
    }
}