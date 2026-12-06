package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.jupiter.api.*;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removePermanentMethodFilter_Test {

    /**
     * A trivial MethodFilter used for map‑population in the tests.
     */
    private static final MethodFilter DUMMY_FILTER = (c, m) -> true;

    /**
     * MethodFilter that blocks the getter “getValue” for {@link Example}.
     *
     * NOTE: In json‑io a {@link MethodFilter} returning {@code true}
     * indicates that the method should be *filtered out* (i.e., ignored).
     * Therefore this filter returns {@code true} only for the
     * {@code Example#getValue} method.
     */
    private static class BlockGetterFilter implements MethodFilter {

        @Override
        public boolean filter(Class<?> clazz, String methodName) {
            // Return true only for Example#getValue – this tells json‑io to ignore it.
            return Example.class.equals(clazz) && "getValue".equals(methodName);
        }
    }

    /**
     * Simple POJO used for the accessor tests (kept from the original test file).
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean state before each test – clear the static map completely.
        baseMethodFilters().clear();
        // Also remove any leftover permanent filter that might be added by other tests.
        WriteOptionsBuilder.removePermanentMethodFilter("tempFilter");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up after each test to avoid side‑effects on other tests.
        baseMethodFilters().clear();
        WriteOptionsBuilder.removePermanentMethodFilter("tempFilter");
    }

    /**
     * Helper that extracts the {@code isMethod()} flag for the accessor that
     * represents the {@code value} property of {@link Example}.
     */
    private static boolean accessorIsMethod(WriteOptions opts) {
        List<Accessor> list = opts.getAccessorsForClass(Example.class);
        Optional<Accessor> opt = list.stream().filter(a -> "value".equals(a.getActualFieldName())).findFirst();
        assertTrue(opt.isPresent(), "Accessor for field 'value' must be present");
        return opt.get().isMethod();
    }

    @Test
    void testRemovePermanentMethodFilterRestoresDefaultBehavior() {
        // --------------------------------------------------------------------
        // GIVEN – a baseline WriteOptions without any permanent method filter
        // --------------------------------------------------------------------
        WriteOptions baseline = new WriteOptionsBuilder().build();
        boolean baselineIsMethod = accessorIsMethod(baseline);
        // --------------------------------------------------------------------
        // WHEN – a permanent method filter that blocks Example#getValue is added
        // --------------------------------------------------------------------
        WriteOptionsBuilder.addPermanentMethodFilter("tempFilter", new BlockGetterFilter());
        WriteOptions afterAdd = new WriteOptionsBuilder().build();
        boolean afterAddIsMethod = accessorIsMethod(afterAdd);
        // --------------------------------------------------------------------
        // THEN – the getter should be ignored (field access only)
        // --------------------------------------------------------------------
        assertTrue(baselineIsMethod, "Baseline should use the method accessor");
        assertFalse(afterAddIsMethod, "After adding the filter the method accessor must be suppressed");
        // --------------------------------------------------------------------
        // WHEN – the permanent filter is removed
        // --------------------------------------------------------------------
        WriteOptionsBuilder.removePermanentMethodFilter("tempFilter");
        WriteOptions afterRemove = new WriteOptionsBuilder().build();
        boolean afterRemoveIsMethod = accessorIsMethod(afterRemove);
        // --------------------------------------------------------------------
        // THEN – the original method accessor is restored
        // --------------------------------------------------------------------
        assertTrue(afterRemoveIsMethod, "After removing the filter the method accessor should be restored");
    }

    /**
     * Removes an existing permanent method filter and verifies that the entry
     * disappears and the map size decreases by one.
     */
    @Test
    void removeExistingFilter_keyPresent_removesEntry() {
        // Arrange – pre‑populate the map with a dummy filter under "filter1".
        baseMethodFilters().put("filter1", DUMMY_FILTER);
        int sizeBefore = baseMethodFilters().size();
        // Act
        WriteOptionsBuilder.removePermanentMethodFilter("filter1");
        // Assert
        assertFalse(baseMethodFilters().containsKey("filter1"), "Map should no longer contain the removed key");
        assertEquals(sizeBefore - 1, baseMethodFilters().size(), "Map size should decrease by one after removal");
    }

    /**
     * Attempts to remove a filter that does not exist; the map must stay unchanged.
     */
    @Test
    void removeNonexistentFilter_mapUnchanged() {
        // Arrange – map contains a different key.
        baseMethodFilters().put("other", DUMMY_FILTER);
        int sizeBefore = baseMethodFilters().size();
        // Act
        WriteOptionsBuilder.removePermanentMethodFilter("nonexistent");
        // Assert
        assertEquals(sizeBefore, baseMethodFilters().size(), "Map size should remain unchanged when removing a non‑existent key");
        assertTrue(baseMethodFilters().containsKey("other"), "Existing entries must remain untouched");
    }

    /**
     * Passing {@code null} as the name should result in a {@link NullPointerException},
     * because {@link java.util.concurrent.ConcurrentHashMap#remove(Object)} does not accept null keys.
     */
    @Test
    void removeFilter_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.removePermanentMethodFilter(null), "Calling removePermanentMethodFilter(null) must throw NullPointerException");
    }

    /**
     * Parameterized test for keys that exist in the map and should be removed.
     * Covers empty string, whitespace‑only, and special‑character keys.
     */
    @ParameterizedTest(name = "remove existing key ''{0}''")
    @ValueSource(strings = { "", "   ", "filter!@#" })
    void removeExistingSpecialKey(String key) {
        // Arrange
        baseMethodFilters().put(key, DUMMY_FILTER);
        int sizeBefore = baseMethodFilters().size();
        // Act
        WriteOptionsBuilder.removePermanentMethodFilter(key);
        // Assert
        assertFalse(baseMethodFilters().containsKey(key), "Key '" + key + "' should have been removed");
        assertEquals(sizeBefore - 1, baseMethodFilters().size(), "Map size should decrease by one after removing key '" + key + "'");
    }

    /**
     * Verifies that attempting to remove any key from an empty map leaves it unchanged.
     */
    @Test
    void removeFromEmptyMap_noEffect() {
        // Pre‑condition: map is empty
        assertTrue(baseMethodFilters().isEmpty(), "Map should be empty before the test");
        // Act
        WriteOptionsBuilder.removePermanentMethodFilter("anyKey");
        // Assert
        assertTrue(baseMethodFilters().isEmpty(), "Map must remain empty after attempting to remove a key");
    }

    /**
     * Removes a specific key from a map containing multiple entries.
     * Ensures only the targeted entry is removed and the others stay intact.
     */
    @Test
    void removeOneOfMultipleEntries_onlyTargetRemoved() {
        // Arrange – populate map with three distinct keys.
        baseMethodFilters().put("filter2", DUMMY_FILTER);
        baseMethodFilters().put("filter3", DUMMY_FILTER);
        baseMethodFilters().put("filter4", DUMMY_FILTER);
        int sizeBefore = baseMethodFilters().size();
        // Act
        WriteOptionsBuilder.removePermanentMethodFilter("filter2");
        // Assert
        assertFalse(baseMethodFilters().containsKey("filter2"), "Removed key should no longer be present");
        assertTrue(baseMethodFilters().containsKey("filter3"), "Other keys must remain");
        assertTrue(baseMethodFilters().containsKey("filter4"), "Other keys must remain");
        assertEquals(sizeBefore - 1, baseMethodFilters().size(), "Map size should decrease by exactly one");
    }

    /**
     * Returns the private static {@code BASE_METHOD_FILTERS} map from
     * {@link WriteOptionsBuilder} via reflection.
     *
     * @return the map that holds permanent method filters
     */
    @SuppressWarnings("unchecked")
    private static Map<String, MethodFilter> baseMethodFilters() {
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
            f.setAccessible(true);
            return (Map<String, MethodFilter>) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access BASE_METHOD_FILTERS", e);
        }
    }
}
