package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_11_SBUTest {

    @Test
    public void testBuild() throws Exception {
        // Build a ReadOptions instance using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // -----------------------------------------------------------------
        // Verify that all collection‑type fields are unmodifiable.
        // The fields are private; we reach them via reflection.
        // -----------------------------------------------------------------
        Class<?> optClass = options.getClass();

        // ---- Map fields -------------------------------------------------
        String[] mapFieldNames = {
                "aliasTypeNames",
                "coercedTypes",
                "customReaderClasses",
                "classFactoryMap",
                "converterOptions",          // contains nested maps, we will test its maps separately
                "excludedFieldNames",
                "fieldsNotImported",
                "customOptions"
        };

        for (String name : mapFieldNames) {
            Field f = optClass.getDeclaredField(name);
            f.setAccessible(true);
            Object value = f.get(options);
            assertNotNull("Map field '" + name + "' should not be null", value);
            assertTrue("Field '" + name + "' should be a Map", value instanceof Map);
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) value;
            try {
                map.put(new Object(), new Object());
                fail("Expected an exception when modifying map field '" + name + "'");
            } catch (Exception ignored) {
                // The map is unmodifiable – it may throw UnsupportedOperationException,
                // ClassCastException (if it validates key/value types), or another RuntimeException.
                // Any exception is acceptable for this test.
            }
        }

        // ---- Set fields -------------------------------------------------
        String[] setFieldNames = {
                "notCustomReadClasses",
                "nonRefClasses"
        };

        for (String name : setFieldNames) {
            Field f = optClass.getDeclaredField(name);
            f.setAccessible(true);
            Object value = f.get(options);
            assertNotNull("Set field '" + name + "' should not be null", value);
            assertTrue("Field '" + name + "' should be a Set", value instanceof Set);
            @SuppressWarnings("unchecked")
            Set<Object> set = (Set<Object>) value;
            try {
                set.add(new Object());
                fail("Expected an exception when modifying set field '" + name + "'");
            } catch (Exception ignored) {
                // The set is unmodifiable – it may throw UnsupportedOperationException,
                // ClassCastException (if it validates element types), etc.
            }
        }

        // ---- List fields ------------------------------------------------
        String[] listFieldNames = {
                "fieldFilters",
                "injectorFactories"
        };

        for (String name : listFieldNames) {
            Field f = optClass.getDeclaredField(name);
            f.setAccessible(true);
            Object value = f.get(options);
            assertNotNull("List field '" + name + "' should not be null", value);
            assertTrue("Field '" + name + "' should be a List", value instanceof List);
            @SuppressWarnings("unchecked")
            List<Object> list = (List<Object>) value;
            try {
                list.add(new Object());
                fail("Expected an exception when modifying list field '" + name + "'");
            } catch (Exception ignored) {
                // The list is unmodifiable – typically UnsupportedOperationException.
            }
        }

        // ---- Nested converterOptions maps --------------------------------
        // converterOptions itself is a private inner class; we test its maps via reflection.
        Field convField = optClass.getDeclaredField("converterOptions");
        convField.setAccessible(true);
        Object convObj = convField.get(options);
        assertNotNull("converterOptions should not be null", convObj);
        Class<?> convClass = convObj.getClass();

        String[] convMapNames = {"converterOverrides", "customOptions"};
        for (String name : convMapNames) {
            Field f = convClass.getDeclaredField(name);
            f.setAccessible(true);
            Object value = f.get(convObj);
            assertNotNull("converterOptions map '" + name + "' should not be null", value);
            assertTrue("converterOptions field '" + name + "' should be a Map", value instanceof Map);
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) value;
            try {
                map.put(new Object(), new Object());
                fail("Expected an exception when modifying converterOptions map '" + name + "'");
            } catch (Exception ignored) {
                // Same reasoning as above – any exception indicates the map is not mutable.
            }
        }
    }
}
