package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

        // Build a fresh WriteOptions instance (the builder may not have a static builder() method
        // in the version of the library used for the kata, so we use the public constructor)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions options = builder.build();

        // Retrieve the alias map – some versions expose it via a getter, others expose the
        // field directly.  We try the getter first and fall back to field access if necessary.
        Map<String, Class<?>> aliasMap;
        try {
            Method getter = WriteOptions.class.getMethod("getAliases");
            //noinspection unchecked
            aliasMap = (Map<String, Class<?>>) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            Field field = WriteOptions.class.getDeclaredField("aliases");
            field.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<String, Class<?>>) field.get(options);
        }

        assertNotNull("Alias map must not be null", aliasMap);
        assertTrue("Alias map must contain the added alias", aliasMap.containsKey(alias));
        assertEquals("Alias must map to the correct class",
                SampleClass.class, aliasMap.get(alias));

        // Clean‑up: remove the permanent alias so it does not affect other tests
        try {
            Field permanentField = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
            permanentField.setAccessible(true);
            //noinspection unchecked
            Map<String, Class<?>> permanentMap = (Map<String, Class<?>>) permanentField.get(null);
            permanentMap.remove(alias);
        } catch (NoSuchFieldException ignored) {
            // If the internal field name changes, the test will still have verified the functionality.
        }
    }
}
