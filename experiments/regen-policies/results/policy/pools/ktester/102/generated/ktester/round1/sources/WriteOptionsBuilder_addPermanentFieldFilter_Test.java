package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentFieldFilter_Test {

    /**
     * Minimal {@link FieldFilter} implementation used only for identity checks.
     */
    private static class DummyFieldFilter implements FieldFilter {

        private final String id;

        DummyFieldFilter(String id) {
            this.id = id;
        }

        @Override
        public boolean filter(Field field) {
            // Simple implementation – never filter out anything.
            return false;
        }

        @Override
        public String toString() {
            return "DummyFieldFilter{" + "id='" + id + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test.
        getBaseFieldFilters().clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any modifications made during a test.
        getBaseFieldFilters().clear();
    }

    /**
     * The static map used by {@link WriteOptionsBuilder#addPermanentFieldFilter(String, FieldFilter)}.
     */
    private static Map<String, FieldFilter> getBaseFieldFilters() {
        try {
            // BASE_FIELD_FILTERS is a private static field; access it via reflection.
            java.lang.reflect.Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
            f.setAccessible(true);
            return (Map<String, FieldFilter>) f.get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access WriteOptionsBuilder.BASE_FIELD_FILTERS", e);
        }
    }

    private static Stream<Arguments> provideNormalBehaviourCases() {
        return Stream.of(Arguments.of("testFilter1", "filter1"), Arguments.of("anotherFilter", "filterX"));
    }

    @Test
    void addPermanentFieldFilter_ShouldStoreFilterInMap() {
        // given
        String filterName = "myFilter";
        FieldFilter filter = mock(FieldFilter.class);
        // when
        WriteOptionsBuilder.addPermanentFieldFilter(filterName, filter);
        // then
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(1, map.size(), "Map should contain exactly one entry");
        assertTrue(map.containsKey(filterName), "Map should contain the supplied filter name");
        assertSame(filter, map.get(filterName), "Map should store the exact filter instance supplied");
    }

    @Test
    void addPermanentFieldFilter_ShouldReplaceExistingEntryWithSameName() {
        // given
        String filterName = "duplicateFilter";
        FieldFilter first = new DummyFieldFilter("first");
        FieldFilter second = new DummyFieldFilter("second");
        // pre‑populate the map
        WriteOptionsBuilder.addPermanentFieldFilter(filterName, first);
        assertSame(first, getBaseFieldFilters().get(filterName));
        // when
        WriteOptionsBuilder.addPermanentFieldFilter(filterName, second);
        // then
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(1, map.size(), "Map should still contain only one entry after replacement");
        assertSame(second, map.get(filterName), "The value should be replaced with the second filter");
    }

    @Test
    void addPermanentFieldFilter_NullName_ShouldThrowNPE() {
        // given
        FieldFilter filter = new DummyFieldFilter("filter");
        // when / then
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentFieldFilter(null, filter), "Passing a null name should result in NullPointerException");
    }

    @Test
    void addPermanentFieldFilter_NullFilter_ShouldThrowNPE() {
        // given
        String name = "validName";
        // when / then
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentFieldFilter(name, null), "Passing a null filter should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] name={0}, filterId={1}")
    @MethodSource("provideNormalBehaviourCases")
    void addPermanentFieldFilter_NormalBehaviour(String name, String filterId) {
        // given
        FieldFilter filter = new DummyFieldFilter(filterId);
        // when
        WriteOptionsBuilder.addPermanentFieldFilter(name, filter);
        // then
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(1, map.size(), () -> "Map should contain exactly one entry for name [" + name + "]");
        assertTrue(map.containsKey(name), () -> "Map should contain the supplied filter name [" + name + "]");
        assertSame(filter, map.get(name), () -> "Map should store the exact filter instance supplied for name [" + name + "]");
    }

    @Test
    void addPermanentFieldFilter_EmptyStringKey_ShouldBeStored() {
        // given
        String emptyKey = "";
        FieldFilter filter = new DummyFieldFilter("emptyKeyFilter");
        // when
        WriteOptionsBuilder.addPermanentFieldFilter(emptyKey, filter);
        // then
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(1, map.size(), "Map should contain exactly one entry for empty key");
        assertTrue(map.containsKey(emptyKey), "Map should contain the empty string key");
        assertSame(filter, map.get(emptyKey), "Stored filter should match the supplied instance");
    }

    @Test
    void addPermanentFieldFilter_WhitespaceKey_ShouldBeStored() {
        // given
        String whitespaceKey = "   ";
        FieldFilter filter = new DummyFieldFilter("whitespaceFilter");
        // when
        WriteOptionsBuilder.addPermanentFieldFilter(whitespaceKey, filter);
        // then
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertEquals(1, map.size(), "Map should contain exactly one entry for whitespace key");
        assertTrue(map.containsKey(whitespaceKey), "Map should contain the whitespace key");
        assertSame(filter, map.get(whitespaceKey), "Stored filter should match the supplied instance");
    }

    @Test
    void addPermanentFieldFilter_ConcurrentUpdates_ShouldRetainAllEntries() throws Exception {
        // given
        String nameA = "filterA";
        String nameB = "filterB";
        FieldFilter filterA = new DummyFieldFilter("A");
        FieldFilter filterB = new DummyFieldFilter("B");
        CountDownLatch startLatch = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<Void> taskA = () -> {
            startLatch.await();
            WriteOptionsBuilder.addPermanentFieldFilter(nameA, filterA);
            return null;
        };
        Callable<Void> taskB = () -> {
            startLatch.await();
            WriteOptionsBuilder.addPermanentFieldFilter(nameB, filterB);
            return null;
        };
        Future<Void> futureA = executor.submit(taskA);
        Future<Void> futureB = executor.submit(taskB);
        // release both threads simultaneously
        startLatch.countDown();
        // wait for completion (with a reasonable timeout)
        futureA.get(2, TimeUnit.SECONDS);
        futureB.get(2, TimeUnit.SECONDS);
        executor.shutdownNow();
        // then
        Map<String, FieldFilter> map = getBaseFieldFilters();
        assertTrue(map.containsKey(nameA), "Map should contain entry for " + nameA);
        assertTrue(map.containsKey(nameB), "Map should contain entry for " + nameB);
        assertSame(filterA, map.get(nameA), "Stored filter for " + nameA + " must be the original instance");
        assertSame(filterB, map.get(nameB), "Stored filter for " + nameB + " must be the original instance");
        assertTrue(map.size() >= 2, "Map size should be at least 2 after concurrent inserts");
    }
}
