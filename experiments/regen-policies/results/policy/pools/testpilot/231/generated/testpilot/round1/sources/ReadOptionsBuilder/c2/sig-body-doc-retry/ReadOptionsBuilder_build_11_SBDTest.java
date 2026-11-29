package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDTest {

    /**
     * Helper that verifies a collection (Map, List or Set) is unmodifiable.
     */
    private static final class UnmodifiableChecker {
        void checkMap(Map<?, ?> map, String name) {
            assertNotNull("Map '" + name + "' should not be null", map);
            try {
                map.put(new Object(), new Object());
                fail("Map '" + name + "' is modifiable; expected unmodifiable");
            } catch (UnsupportedOperationException ignored) {
                // expected
            }
        }

        void checkList(List<?> list, String name) {
            assertNotNull("List '" + name + "' should not be null", list);
            try {
                list.add(new Object());
                fail("List '" + name + "' is modifiable; expected unmodifiable");
            } catch (UnsupportedOperationException ignored) {
                // expected
            }
        }

        void checkSet(Set<?> set, String name) {
            assertNotNull("Set '" + name + "' should not be null", set);
            try {
                set.add(new Object());
                fail("Set '" + name + "' is modifiable; expected unmodifiable");
            } catch (UnsupportedOperationException ignored) {
                // expected
            }
        }
    }

    @Test
    public void testBuild() {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        UnmodifiableChecker checker = new UnmodifiableChecker();

        // -----------------------------------------------------------------
        // Verify a selection of collections are unmodifiable after build().
        // -----------------------------------------------------------------
        // Map fields
        checker.checkMap(options.getAliasTypeNames(), "aliasTypeNames");
        checker.checkMap(options.getCustomOptions(), "customOptions");
        checker.checkMap(options.getExcludedFieldNames(), "excludedFieldNames");
        checker.checkMap(options.getFieldsNotImported(), "fieldsNotImported");

        // List fields
        checker.checkList(options.getFieldFilters(), "fieldFilters");
        checker.checkList(options.getInjectorFactories(), "injectorFactories");

        // Set fields
        checker.checkSet(options.getNonRefClasses(), "nonRefClasses");
        checker.checkSet(options.getNotCustomReadClasses(), "notCustomReadClasses");

        // -----------------------------------------------------------------
        // Additionally verify that the internal converter options are also
        // wrapped in unmodifiable maps.
        // -----------------------------------------------------------------
        ReadOptions.ConverterOptions convOpts = options.getConverterOptions();
        assertNotNull("converterOptions should not be null", convOpts);

        // converterOverrides map
        checker.checkMap(convOpts.getConverterOverrides(), "converterOverrides");

        // customOptions map inside converter options
        checker.checkMap(convOpts.getCustomOptions(), "converterCustomOptions");
    }
}
