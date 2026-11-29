package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SBDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // The class we will alias and the alias we expect
        Class<?> targetClass = java.util.ArrayList.class;
        String alias = "ArrayList";

        // -----------------------------------------------------------------
        // 1. Obtain the private static BASE_ALIAS_MAPPINGS map via reflection
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseAliasMap = (Map<String, String>) mapField.get(null);

        // -----------------------------------------------------------------
        // 2. Ensure a clean state: remove any pre‑existing entry for the class
        // -----------------------------------------------------------------
        String className = targetClass.getName();
        String previous = baseAliasMap.remove(className);

        try {
            // -----------------------------------------------------------------
            // 3. Call the method under test
            // -----------------------------------------------------------------
            WriteOptionsBuilder.addPermanentAlias(targetClass, alias);

            // -----------------------------------------------------------------
            // 4. Verify that the static map now contains the expected entry
            // -----------------------------------------------------------------
            assertTrue("BASE_ALIAS_MAPPINGS should contain the new alias",
                    baseAliasMap.containsKey(className));
            assertEquals("Alias value should match the one supplied",
                    alias, baseAliasMap.get(className));

            // -----------------------------------------------------------------
            // 5. Verify that a newly created WriteOptions instance inherits the alias
            // -----------------------------------------------------------------
            // WriteOptionsBuilder has a static factory method `builder()` that returns a
            // builder instance; the resulting WriteOptions should expose its alias map.
            // Because the exact API of WriteOptions is not public, we again use reflection.
            WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
            Object writeOptions = builder.build(); // returns WriteOptions

            // The WriteOptions class holds a map called `aliasMap` (the actual name may differ).
            // We attempt to locate a field of type Map that contains the alias we added.
            Field[] fields = writeOptions.getClass().getDeclaredFields();
            boolean aliasFoundInOptions = false;
            for (Field f : fields) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<String, String> optMap = (Map<String, String>) f.get(writeOptions);
                    if (alias.equals(optMap.get(className))) {
                        aliasFoundInOptions = true;
                        break;
                    }
                }
            }
            assertTrue("WriteOptions created after adding a permanent alias should contain that alias",
                    aliasFoundInOptions);
        } finally {
            // -----------------------------------------------------------------
            // 6. Clean up: restore the map to its original state
            // -----------------------------------------------------------------
            if (previous != null) {
                baseAliasMap.put(className, previous);
            } else {
                baseAliasMap.remove(className);
            }
        }
    }
}
