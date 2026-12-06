package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_STest {

    // Simple dummy class used for aliasing
    private static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange: create a builder and add a permanent alias
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "DummyAlias";
        builder.addPermanentAlias(Dummy.class, alias);

        // Act: build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to locate the internal permanent‑alias map inside ReadOptions.
        // The exact field name may differ between library versions, so we search for
        // any field of type Map that contains the expected alias.
        Map<String, Class<?>> aliasMap = null;
        for (Field f : ReadOptions.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Class<?>> candidate = (Map<String, Class<?>>) f.get(options);
                if (candidate != null && candidate.containsKey(alias)) {
                    aliasMap = candidate;
                    break;
                }
            }
        }

        // Assert: the map was found and contains the expected alias pointing to Dummy.class
        assertNotNull("Permanent alias map should be present in ReadOptions", aliasMap);
        assertTrue("Alias map should contain the added alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class", Dummy.class, aliasMap.get(alias));
    }
}
