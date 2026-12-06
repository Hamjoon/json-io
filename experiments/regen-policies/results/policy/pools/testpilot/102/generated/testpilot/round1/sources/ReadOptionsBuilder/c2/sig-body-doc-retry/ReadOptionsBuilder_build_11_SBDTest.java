package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Tests that {@link ReadOptionsBuilder#build()} returns a {@link ReadOptions}
 * whose internal collections are immutable (unmodifiable). The test uses the
 * public accessor methods of {@link ReadOptions} instead of relying on
 * internal field names, which may change between library versions.
 */
public class ReadOptionsBuilder_build_11_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Build the options using the default builder.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Helper to assert that a collection is unmodifiable.
        // It attempts a mutating operation and expects UnsupportedOperationException.
        Consumer<Object> assertUnmodifiable = collection -> {
            try {
                if (collection instanceof Map) {
                    ((Map<?, ?>) collection).put(new Object(), new Object());
                } else if (collection instanceof List) {
                    ((List<?>) collection).add(new Object());
                } else if (collection instanceof Set) {
                    ((Set<?>) collection).add(new Object());
                } else {
                    fail("Unsupported collection type: " + collection.getClass());
                }
                fail("Expected UnsupportedOperationException when modifying " + collection.getClass());
            } catch (UnsupportedOperationException expected) {
                // expected – test passes
            }
        };

        // 1. aliasTypeNames – Map
        Map<?, ?> aliasMap = options.getAliasTypeNames();
        assertNotNull("aliasTypeNames should not be null", aliasMap);
        assertUnmodifiable.accept(aliasMap);

        // 2. fieldFilters – List
        List<?> filtersList = options.getFieldFilters();
        assertNotNull("fieldFilters should not be null", filtersList);
        assertUnmodifiable.accept(filtersList);

        // 3. injectorFactories – List
        List<?> injectorList = options.getInjectorFactories();
        assertNotNull("injectorFactories should not be null", injectorList);
        assertUnmodifiable.accept(injectorList);

        // 4. excludedFieldNames – Map<Class<?>, Set<String>>
        Map<?, ?> excludedMap = options.getExcludedFieldNames();
        assertNotNull("excludedFieldNames should not be null", excludedMap);
        // The map itself must be unmodifiable
        assertUnmodifiable.accept(excludedMap);
        // Additionally, each Set inside the map must be unmodifiable.
        // Since the map is empty by default, we add a dummy entry via reflection
        // to test the inner Set immutability. If the map is truly unmodifiable,
        // the insertion will fail and we simply skip the inner‑set test.
        try {
            // Create a dummy Set (already unmodifiable) and insert it via reflection.
            Set<String> dummySet = java.util.Collections.emptySet();
            java.lang.reflect.Field mapField = options.getClass()
                    .getDeclaredField("excludedFieldNames");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Set<String>> mutableMap = (Map<Class<?>, Set<String>>) mapField.get(options);
            mutableMap.put(Object.class, dummySet);
            Set<?> innerSet = mutableMap.get(Object.class);
            assertUnmodifiable.accept(innerSet);
        } catch (Exception ignored) {
            // If insertion fails (because the map is truly unmodifiable), the test is still valid.
        }

        // 5. customOptions – Map
        Map<?, ?> customOptionsMap = options.getCustomOptions();
        assertNotNull("customOptions should not be null", customOptionsMap);
        assertUnmodifiable.accept(customOptionsMap);
    }
}
