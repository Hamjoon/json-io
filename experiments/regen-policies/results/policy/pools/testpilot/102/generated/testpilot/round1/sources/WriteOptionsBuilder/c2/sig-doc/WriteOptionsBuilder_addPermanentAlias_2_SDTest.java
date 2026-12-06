package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SDTest {

    // Simple class used for aliasing in the test
    public static class SampleClass {
        // no content needed
    }

    @Test
    public void testAddPermanentAlias() throws Exception {
        final String alias = "SampleAlias";

        // Add a permanent alias – this should affect every new WriteOptions instance
        WriteOptionsBuilder.addPermanentAlias(SampleClass.class, alias);

        // Build a fresh WriteOptions instance and verify the alias is present
        WriteOptions options = WriteOptionsBuilder.builder().build();
        Map<String, Class<?>> aliasMap = options.getAliases();

        assertNotNull("Alias map must not be null", aliasMap);
        assertTrue("Alias map must contain the added alias", aliasMap.containsKey(alias));
        assertEquals("Alias must map to the correct class",
                SampleClass.class, aliasMap.get(alias));

        // Clean‑up: remove the permanent alias so it does not affect other tests
        try {
            Field permanentField = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
            permanentField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> permanentMap = (Map<String, Class<?>>) permanentField.get(null);
            permanentMap.remove(alias);
        } catch (NoSuchFieldException ignored) {
            // If the internal field name changes, the test will still have verified the functionality.
        }
    }
}
