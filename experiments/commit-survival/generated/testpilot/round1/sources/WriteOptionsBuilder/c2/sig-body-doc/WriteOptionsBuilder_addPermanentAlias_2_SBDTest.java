package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentAlias(Class, String)}.
 */
public class WriteOptionsBuilder_addPermanentAlias_2_SBDTest {

    /** Simple class used only for alias testing. */
    public static class DummyClass {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // The static map that holds permanent aliases inside WriteOptionsBuilder
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseMap = (Map<String, String>) baseMapField.get(null);

        String className = DummyClass.class.getName();
        String alias = "DummyAlias";

        // Ensure clean state before the test runs
        baseMap.remove(className);

        try {
            // Add the permanent alias
            WriteOptionsBuilder.addPermanentAlias(DummyClass.class, alias);

            // Build a fresh WriteOptions instance – it should contain the alias
            WriteOptions options = WriteOptionsBuilder.builder().build();

            // The WriteOptions class stores its aliases in a private field named "aliases"
            Field aliasesField = options.getClass().getDeclaredField("aliases");
            aliasesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> aliases = (Map<String, String>) aliasesField.get(options);

            // Verify that the alias is present and correct
            assertThat("Alias map should contain the class name as key", aliases, Matchers.hasKey(className));
            assertEquals("Alias value should match the one added", alias, aliases.get(className));
        } finally {
            // Clean up the static map so other tests are not affected
            baseMap.remove(className);
        }
    }
}
