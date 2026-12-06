package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentFieldFilter_Test {

    /**
     * Holds a reference to the private static map that stores permanent field filters.
     */
    private static Map<String, FieldFilter> baseFieldFilters;

    /**
     * Simple {@link FieldFilter} implementation used only for testing.
     * It stores an identifier so we can differentiate instances.
     */
    private static final class DummyFieldFilter implements FieldFilter {

        private final String id;

        DummyFieldFilter(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "DummyFieldFilter(" + id + ")";
        }

        // The real FieldFilter interface defines a single method `filter(Field)`.
        // For the purpose of these tests we simply accept every field.
        @Override
        public boolean filter(Field field) {
            return true;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof DummyFieldFilter))
                return false;
            DummyFieldFilter that = (DummyFieldFilter) o;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field BASE_FIELD_FILTERS via reflection once.
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        f.setAccessible(true);
        // The field is static, so pass null as the target instance.
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> map = (Map<String, FieldFilter>) f.get(null);
        baseFieldFilters = map;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        baseFieldFilters.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid cross‑test contamination.
        baseFieldFilters.clear();
    }

    private static Stream<Arguments> basicInsertionProvider() {
        return Stream.of(Arguments.of("myFilter", new DummyFieldFilter("A")), Arguments.of("anotherFilter", new DummyFieldFilter("B")));
    }

    @Test
    void addPermanentFieldFilter_registersFilterSuccessfully(@Mock FieldFilter mockFilter) {
        // GIVEN
        String filterName = "myTestFilter";
        // WHEN
        WriteOptionsBuilder.addPermanentFieldFilter(filterName, mockFilter);
        // THEN
        assertTrue(baseFieldFilters.containsKey(filterName), "BASE_FIELD_FILTERS should contain the newly added filter name");
        assertSame(mockFilter, baseFieldFilters.get(filterName), "The stored filter should be the same instance that was supplied");
    }

    @Test
    void addPermanentFieldFilter_nullName_throwsNullPointerException(@Mock FieldFilter mockFilter) {
        // GIVEN
        String nullName = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentFieldFilter(nullName, mockFilter), "Passing a null name should result in NullPointerException because ConcurrentHashMap does not allow null keys");
    }

    @Test
    void addPermanentFieldFilter_nullFilter_throwsNullPointerException() {
        // GIVEN
        String filterName = "filterWithNull";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentFieldFilter(filterName, null), "Passing a null filter should result in NullPointerException because ConcurrentHashMap does not allow null values");
    }

    @ParameterizedTest(name = "[{index}] name=''{0}''")
    @MethodSource("basicInsertionProvider")
    void addPermanentFieldFilter_basicInsertion(String name, DummyFieldFilter filter) {
        // WHEN
        WriteOptionsBuilder.addPermanentFieldFilter(name, filter);
        // THEN
        assertTrue(baseFieldFilters.containsKey(name), "Map should contain the newly added filter name");
        assertSame(filter, baseFieldFilters.get(name), "Stored filter must be the exact instance supplied");
    }

    @Test
    void addPermanentFieldFilter_overwriteExisting() {
        // GIVEN first insertion
        String dupName = "dupFilter";
        DummyFieldFilter first = new DummyFieldFilter("first");
        WriteOptionsBuilder.addPermanentFieldFilter(dupName, first);
        assertSame(first, baseFieldFilters.get(dupName));
        // WHEN second insertion with same name but different filter
        DummyFieldFilter second = new DummyFieldFilter("second");
        WriteOptionsBuilder.addPermanentFieldFilter(dupName, second);
        // THEN the map should now reference the second filter
        assertSame(second, baseFieldFilters.get(dupName), "Second insertion should replace the previous filter");
        assertEquals(1, baseFieldFilters.size(), "Map size should remain 1 after overwriting");
    }

    @Test
    void addPermanentFieldFilter_concurrentAdds() throws Exception {
        final int THREAD_COUNT = 20;
        // 20 * 5 = 100 total entries
        final int FILTERS_PER_THREAD = 5;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch latch = new CountDownLatch(THREAD_COUNT);
        ConcurrentMap<String, DummyFieldFilter> expected = new ConcurrentHashMap<>();
        for (int t = 0; t < THREAD_COUNT; t++) {
            final int threadIdx = t;
            executor.submit(() -> {
                try {
                    for (int i = 0; i < FILTERS_PER_THREAD; i++) {
                        int globalIdx = threadIdx * FILTERS_PER_THREAD + i;
                        String name = "filter" + globalIdx;
                        DummyFieldFilter filter = new DummyFieldFilter(String.valueOf(globalIdx));
                        // Record what we expect to be stored.
                        expected.put(name, filter);
                        WriteOptionsBuilder.addPermanentFieldFilter(name, filter);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        // Wait for all tasks to finish (with a timeout to avoid deadlock in CI)
        assertTrue(latch.await(5, TimeUnit.SECONDS), "All threads should finish within timeout");
        executor.shutdownNow();
        // THEN: map size must be 100 and each entry must match the expected filter
        assertEquals(THREAD_COUNT * FILTERS_PER_THREAD, baseFieldFilters.size(), "Map should contain exactly 100 entries after concurrent adds");
        expected.forEach((k, v) -> {
            assertTrue(baseFieldFilters.containsKey(k), "Map should contain key: " + k);
            assertSame(v, baseFieldFilters.get(k), "Filter instance for key '" + k + "' should be the one that was added");
        });
    }
}
