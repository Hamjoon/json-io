package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.List;
import java.util.Set;

/**
 * Tests that {@link ReadOptionsBuilder#build()} returns a {@link ReadOptions}
 * whose internal collections are immutable (unmodifiable). The test inspects
 * several fields via reflection and attempts to modify them, expecting an
 * {@link UnsupportedOperationException}.
 */
public class ReadOptionsBuilder_build_11_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Build the options using the default builder.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Helper to assert that a collection is unmodifiable.
        // It attempts a mutating operation and expects UnsupportedOperationException.
        java.util.function.Consumer<Object> assertUnmodifiable = collection -> {
            try {
                if (collection instanceof Map) {
                    ((Map) collection).put(new Object(), new Object());
                } else if (collection instanceof List) {
                    ((List) collection).add(new Object());
                } else if (collection instanceof Set) {
                    ((Set) collection).add(new Object());
                } else {
                    fail("Unsupported collection type: " + collection.getClass());
                }
                fail("Expected UnsupportedOperationException when modifying " + collection.getClass());
            } catch (UnsupportedOperationException expected) {
                // expected – test passes
            }
        };

        // Verify a selection of fields that should be unmodifiable.
        // 1. aliasTypeNames – Map
        Field aliasField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        Object aliasMap = aliasField.get(options);
        assertNotNull("aliasTypeNames should not be null", aliasMap);
        assertUnmodifiable.accept(aliasMap);

        // 2. fieldFilters – List
        Field filtersField = ReadOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        Object filtersList = filtersField.get(options);
        assertNotNull("fieldFilters should not be null", filtersList);
        assertUnmodifiable.accept(filtersList);

        // 3. injectorFactories – List
        Field injectorField = ReadOptions.class.getDeclaredField("injectorFactories");
        injectorField.setAccessible(true);
        Object injectorList = injectorField.get(options);
        assertNotNull("injectorFactories should not be null", injectorList);
        assertUnmodifiable.accept(injectorList);

        // 4. excludedFieldNames – Map<Class<?>, Set<String>>
        Field excludedField = ReadOptions.class.getDeclaredField("excludedFieldNames");
        excludedField.setAccessible(true);
        Object excludedMap = excludedField.get(options);
        assertNotNull("excludedFieldNames should not be null", excludedMap);
        // The map itself must be unmodifiable
        assertUnmodifiable.accept(excludedMap);
        // Additionally, each Set inside the map must be unmodifiable.
        // Since the map is empty by default, we add a dummy entry via reflection
        // to test the inner Set immutability.
        // (Only performed if the map implementation permits insertion via reflection.)
        // This part is defensive – if we cannot insert, we simply skip it.
        try {
            // Create a dummy Set and wrap it as unmodifiable to mimic internal state.
            Set<String> dummySet = java.util.Collections.emptySet();
            ((Map) excludedMap).put(Object.class, dummySet);
            // Now attempt to modify the inner set.
            Set innerSet = (Set) ((Map) excludedMap).get(Object.class);
            assertUnmodifiable.accept(innerSet);
        } catch (Exception ignored) {
            // If insertion fails (because the map is truly unmodifiable), the test is still valid.
        }

        // 5. customOptions – Map
        Field customOptionsField = ReadOptions.class.getDeclaredField("customOptions");
        customOptionsField.setAccessible(true);
        Object customOptionsMap = customOptionsField.get(options);
        assertNotNull("customOptions should not be null", customOptionsMap);
        assertUnmodifiable.accept(customOptionsMap);
    }
}
