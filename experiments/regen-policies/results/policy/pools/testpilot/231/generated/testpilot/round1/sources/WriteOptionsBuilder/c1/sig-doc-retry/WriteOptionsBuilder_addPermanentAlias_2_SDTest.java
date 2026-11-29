package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a simple class to be aliased and the alias string.
        // -----------------------------------------------------------------
        class SampleClass {}

        final String alias = "SampleAlias";

        // -----------------------------------------------------------------
        // Act – add a permanent alias and create a fresh WriteOptions instance.
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAlias(SampleClass.class, alias);
        WriteOptions options = new WriteOptionsBuilder().build();

        // -----------------------------------------------------------------
        // Assert – the alias map inside WriteOptions must contain the entry.
        // -----------------------------------------------------------------
        // WriteOptions exposes the alias map via a package‑private getter.
        // Because this test resides in the same package we can call it directly.
        Map<String, Class<?>> aliasMap = options.getClassAliases();

        assertNotNull("Alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the added alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class",
                SampleClass.class, aliasMap.get(alias));

        // -----------------------------------------------------------------
        // Cleanup – remove the permanent alias so it does not affect other tests.
        // -----------------------------------------------------------------
        try {
            Field permanentField = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
            permanentField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, String> permanentMap = (Map<Class<?>, String>) permanentField.get(null);
            permanentMap.remove(SampleClass.class);
        } catch (NoSuchFieldException ignored) {
            // If the implementation changes and the field disappears, we simply ignore.
        }
    }
}
