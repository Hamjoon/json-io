package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.AliasApplier;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.lang.reflect.Array;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_50_SBTest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Record the calls made to the AliasApplier
        final List<String> recorded = new ArrayList<>();

        AliasApplier applier = new AliasApplier() {
            @Override
            public void apply(Class<?> clazz, String alias) {
                recorded.add(clazz.getName() + "=" + alias);
            }
        };

        // Invoke the method under test
        ReadOptionsBuilder.loadBaseAliasMappings(applier);

        // Load the same alias map that the method uses
        Map<String, String> aliasMap = MetaUtils.loadMapDefinition("config/aliases.txt");
        assertNotNull("Alias map should not be null", aliasMap);
        assertFalse("Alias map should contain entries", aliasMap.isEmpty());

        // Build the expected set of "className=alias" strings
        Set<String> expected = new HashSet<>();

        for (Map.Entry<String, String> entry : aliasMap.entrySet()) {
            String className = entry.getKey();
            String alias = entry.getValue();

            Class<?> clazz;
            try {
                clazz = Class.forName(className, false, Thread.currentThread().getContextClassLoader());
            } catch (ClassNotFoundException e) {
                // The production code prints a message and skips this entry – we do the same.
                continue;
            }

            // base class
            expected.add(clazz.getName() + "=" + alias);

            // 1‑D array
            Class<?> clazz1 = Array.newInstance(clazz, 0).getClass();
            expected.add(clazz1.getName() + "=" + alias + "[]");

            // 2‑D array
            Class<?> clazz2 = Array.newInstance(clazz1, 0).getClass();
            expected.add(clazz2.getName() + "=" + alias + "[][]");

            // 3‑D array
            Class<?> clazz3 = Array.newInstance(clazz2, 0).getClass();
            expected.add(clazz3.getName() + "=" + alias + "[][][]");
        }

        // Convert the recorded list to a set for order‑independent comparison
        Set<String> actual = new HashSet<>(recorded);

        // Verify that every expected mapping was applied and no extra mappings were added
        assertEquals("The set of applied alias mappings does not match the expected set", expected, actual);
    }
}
