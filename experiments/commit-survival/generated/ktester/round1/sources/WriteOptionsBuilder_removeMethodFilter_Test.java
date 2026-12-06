package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removeMethodFilter_Test {

    /**
     * The builder under test.
     */
    private WriteOptionsBuilder builder;

    //     @Mock
    private MethodFilter mockFilter;

    /**
     * The options instance that actually holds the configuration data.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Internal holder for the options data.  Only the method‑filter map is
     * required for the tests.
     */
    public static class DefaultWriteOptions {

        /**
         * Map that stores method filters by name. LinkedHashMap preserves insertion order.
         */
//         private final Map<String, MethodFilter> methodFilters = new LinkedHashMap<>();
    }

    //     @BeforeEach
    void setupBeforeEach() {
        builder = new WriteOptionsBuilder();
    }

    // -----------------------------------------------------------------------
    DefaultWriteOptions getOptions() {
        return options;
    }

    /**
     * Helper that uses reflection to obtain the private {@code methodFilters}
     * map from the builder's {@code DefaultWriteOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<String, MethodFilter> getMethodFiltersMap() throws Exception {
        // Access WriteOptionsBuilder.options
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        // Access DefaultWriteOptions.methodFilters
        Field methodFiltersField = options.getClass().getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        return (Map<String, MethodFilter>) methodFiltersField.get(options);
    }

    @Test
    void removeMethodFilterReturnsSameBuilderInstance() throws Exception {
        // Arrange
        builder.addMethodFilter("myFilter", mockFilter);
        Map<String, MethodFilter> before = getMethodFiltersMap();
        assertTrue(before.containsKey("myFilter"), "precondition: filter must be present");
        // Act
        WriteOptionsBuilder returned = builder.removeMethodFilter("myFilter");
        // Assert
        assertSame(builder, returned, "removeMethodFilter should return the same builder instance");
        Map<String, MethodFilter> after = getMethodFiltersMap();
        assertFalse(after.containsKey("myFilter"), "filter should have been removed");
    }

    @Test
    void removeExistingMethodFilterDoesNotThrowAndLeavesBuilderUsable() throws Exception {
        // Arrange
        builder.addMethodFilter("existing", mockFilter);
        assertTrue(getMethodFiltersMap().containsKey("existing"));
        // Act & Assert
        assertDoesNotThrow(() -> builder.removeMethodFilter("existing"), "Removing an existing filter must not throw");
        // Builder should still be functional – we can add a filter with the same name again.
        assertDoesNotThrow(() -> builder.addMethodFilter("existing", mockFilter), "Builder must remain usable after removal");
        assertTrue(getMethodFiltersMap().containsKey("existing"), "Filter should be present after re‑adding");
    }

    @Test
    void removeNonExistingMethodFilterDoesNotThrow() throws Exception {
        // Act & Assert
        assertDoesNotThrow(() -> builder.removeMethodFilter("nonexistent"), "Removing a non‑existent filter must be a no‑op and not throw");
        assertTrue(getMethodFiltersMap().isEmpty(), "Internal map should remain empty when nothing was added");
    }

    @Test
    void removeMethodFilterWithNullArgumentDoesNotThrow() throws Exception {
        // Arrange – map is initially empty
        assertTrue(getMethodFiltersMap().isEmpty());
        // Act & Assert
        assertDoesNotThrow(() -> builder.removeMethodFilter(null), "Calling removeMethodFilter(null) must not throw");
        assertTrue(getMethodFiltersMap().isEmpty(), "Map must stay unchanged after null removal");
    }

    @Test
    void removeMethodFilterWithEmptyStringName() throws Exception {
        // Arrange
        builder.addMethodFilter("", mockFilter);
        Map<String, MethodFilter> map = getMethodFiltersMap();
        assertTrue(map.containsKey(""), "Empty‑named filter should be present before removal");
        // Act
        builder.removeMethodFilter("");
        // Assert
        map = getMethodFiltersMap();
        assertFalse(map.containsKey(""), "Empty‑named filter must be removed");
    }

    @Test
    void removeMethodFilterIsCaseSensitive() throws Exception {
        // Arrange: lower‑case name
        builder.addMethodFilter("testfilter", mockFilter);
        Map<String, MethodFilter> map = getMethodFiltersMap();
        assertTrue(map.containsKey("testfilter"));
        // Act: attempt to remove with different case
        builder.removeMethodFilter("TestFilter");
        // Assert: map unchanged
        map = getMethodFiltersMap();
        assertTrue(map.containsKey("testfilter"), "Removal should be case‑sensitive; original entry must remain");
        assertEquals(1, map.size(), "Map size must stay unchanged");
    }

    @Test
    void removeMethodFilterMultipleFiltersSequentially() throws Exception {
        // Arrange: add two filters
        builder.addMethodFilter("filterA", mockFilter);
        builder.addMethodFilter("filterB", mockFilter);
        Map<String, MethodFilter> map = getMethodFiltersMap();
        assertEquals(2, map.size());
        assertTrue(map.containsKey("filterA"));
        assertTrue(map.containsKey("filterB"));
        // Act: remove filterA
        builder.removeMethodFilter("filterA");
        map = getMethodFiltersMap();
        assertEquals(1, map.size(), "After removing filterA only one entry should remain");
        assertFalse(map.containsKey("filterA"));
        assertTrue(map.containsKey("filterB"));
        // Act: remove filterB
        builder.removeMethodFilter("filterB");
        map = getMethodFiltersMap();
        assertTrue(map.isEmpty(), "All filters should be removed, map must be empty");
    }

    @Test
    void removeMethodFilterIdempotentRemoval() throws Exception {
        // Arrange
        builder.addMethodFilter("alreadyRemoved", mockFilter);
        assertTrue(getMethodFiltersMap().containsKey("alreadyRemoved"));
        // First removal
        builder.removeMethodFilter("alreadyRemoved");
        assertFalse(getMethodFiltersMap().containsKey("alreadyRemoved"));
        // Second removal – should be a no‑op and not throw
        assertDoesNotThrow(() -> builder.removeMethodFilter("alreadyRemoved"), "Second removal of the same filter must not throw");
        assertTrue(getMethodFiltersMap().isEmpty(), "Map must stay empty after idempotent removal");
    }
}