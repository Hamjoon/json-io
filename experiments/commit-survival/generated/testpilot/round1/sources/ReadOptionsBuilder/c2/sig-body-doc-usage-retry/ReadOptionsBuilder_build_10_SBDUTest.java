package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SBDUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance with the default builder (no custom configuration)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Helper that checks a collection/map is unmodifiable by trying to modify it
        // and expecting an UnsupportedOperationException.
        java.util.function.Consumer<Object> assertUnmodifiable = collectionOrMap -> {
            try {
                if (collectionOrMap instanceof Map) {
                    // Use raw types to avoid generic capture issues
                    ((Map) collectionOrMap).put(new Object(), new Object());
                } else if (collectionOrMap instanceof Collection) {
                    ((Collection) collectionOrMap).add(new Object());
                } else {
                    fail("Unsupported type for unmodifiable check: " + collectionOrMap.getClass());
                }
                fail("Expected UnsupportedOperationException when modifying an unmodifiable collection/map");
            } catch (UnsupportedOperationException ignored) {
                // expected
            }
        };

        // Verify each of the internal collections/maps is unmodifiable.
        // The fields are package‑private in ReadOptions, so we access them via reflection.
        // Only a representative subset is checked – the builder sets many more, but the
        // pattern is the same for all of them.

        // aliasTypeNames : Map
        Field aliasField = ReadOptions.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        Map<?, ?> aliasMap = (Map<?, ?>) aliasField.get(options);
        assertNotNull("aliasTypeNames map should not be null", aliasMap);
        assertUnmodifiable.accept(aliasMap);

        // coercedTypes : Map
        Field coercedField = ReadOptions.class.getDeclaredField("coercedTypes");
        coercedField.setAccessible(true);
        Map<?, ?> coercedMap = (Map<?, ?>) coercedField.get(options);
        assertNotNull("coercedTypes map should not be null", coercedMap);
        assertUnmodifiable.accept(coercedMap);

        // notCustomReadClasses : Set (treated as Collection)
        Field notCustomField = ReadOptions.class.getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        Collection<?> notCustomSet = (Collection<?>) notCustomField.get(options);
        assertNotNull("notCustomReadClasses set should not be null", notCustomSet);
        assertUnmodifiable.accept(notCustomSet);

        // classFactoryMap : Map
        Field factoryMapField = ReadOptions.class.getDeclaredField("classFactoryMap");
        factoryMapField.setAccessible(true);
        Map<?, ?> factoryMap = (Map<?, ?>) factoryMapField.get(options);
        assertNotNull("classFactoryMap should not be null", factoryMap);
        assertUnmodifiable.accept(factoryMap);

        // fieldFilters : List (treated as Collection)
        Field filtersField = ReadOptions.class.getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        Collection<?> filtersList = (Collection<?>) filtersField.get(options);
        assertNotNull("fieldFilters list should not be null", filtersList);
        assertUnmodifiable.accept(filtersList);

        // injectorFactories : List (treated as Collection)
        Field injectorField = ReadOptions.class.getDeclaredField("injectorFactories");
        injectorField.setAccessible(true);
        Collection<?> injectorList = (Collection<?>) injectorField.get(options);
        assertNotNull("injectorFactories list should not be null", injectorList);
        assertUnmodifiable.accept(injectorList);
    }
}
