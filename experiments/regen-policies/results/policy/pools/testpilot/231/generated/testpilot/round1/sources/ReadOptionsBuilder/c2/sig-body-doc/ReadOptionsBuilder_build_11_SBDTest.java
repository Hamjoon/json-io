package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBDTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // Helper that checks a collection field is unmodifiable.
        // -----------------------------------------------------------------
        class UnmodifiableChecker {
            void checkMap(String fieldName) throws Exception {
                Field f = options.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                Object value = f.get(options);
                assertTrue("Field '" + fieldName + "' should be a Map", value instanceof Map);
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) value;
                // the map may be empty – that's fine, we only care about mutability
                try {
                    map.put(new Object(), new Object());
                    fail("Map field '" + fieldName + "' is modifiable; expected unmodifiable");
                } catch (UnsupportedOperationException ignored) {
                    // expected
                }
            }

            void checkList(String fieldName) throws Exception {
                Field f = options.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                Object value = f.get(options);
                assertTrue("Field '" + fieldName + "' should be a List", value instanceof List);
                @SuppressWarnings("unchecked")
                List<Object> list = (List<Object>) value;
                try {
                    list.add(new Object());
                    fail("List field '" + fieldName + "' is modifiable; expected unmodifiable");
                } catch (UnsupportedOperationException ignored) {
                    // expected
                }
            }

            void checkSet(String fieldName) throws Exception {
                Field f = options.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                Object value = f.get(options);
                assertTrue("Field '" + fieldName + "' should be a Set", value instanceof Set);
                @SuppressWarnings("unchecked")
                Set<Object> set = (Set<Object>) value;
                try {
                    set.add(new Object());
                    fail("Set field '" + fieldName + "' is modifiable; expected unmodifiable");
                } catch (UnsupportedOperationException ignored) {
                    // expected
                }
            }
        }

        UnmodifiableChecker checker = new UnmodifiableChecker();

        // -----------------------------------------------------------------
        // Verify a selection of collections are unmodifiable after build().
        // -----------------------------------------------------------------
        // Map fields
        checker.checkMap("aliasTypeNames");
        checker.checkMap("customOptions");
        checker.checkMap("excludedFieldNames");
        checker.checkMap("fieldsNotImported");

        // List fields
        checker.checkList("fieldFilters");
        checker.checkList("injectorFactories");

        // Set fields
        checker.checkSet("nonRefClasses");
        checker.checkSet("notCustomReadClasses");

        // -----------------------------------------------------------------
        // Additionally verify that the internal converter options are also
        // wrapped in unmodifiable maps.
        // -----------------------------------------------------------------
        Field convOptField = options.getClass().getDeclaredField("converterOptions");
        convOptField.setAccessible(true);
        Object convOpts = convOptField.get(options);
        Class<?> convClass = convOpts.getClass();

        // converterOverrides map
        Field overridesField = convClass.getDeclaredField("converterOverrides");
        overridesField.setAccessible(true);
        Object overrides = overridesField.get(convOpts);
        assertTrue(overrides instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Object> overridesMap = (Map<Object, Object>) overrides;
        try {
            overridesMap.put(new Object(), new Object());
            fail("converterOverrides map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // customOptions map inside converter options
        Field customOptsField = convClass.getDeclaredField("customOptions");
        customOptsField.setAccessible(true);
        Object customOpts = customOptsField.get(convOpts);
        assertTrue(customOpts instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Object> customOptsMap = (Map<Object, Object>) customOpts;
        try {
            customOptsMap.put(new Object(), new Object());
            fail("converter customOptions map should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
