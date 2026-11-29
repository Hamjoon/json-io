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

        // Use reflection to obtain the internal permanent alias map
        Field aliasField = ReadOptions.class.getDeclaredField("permanentAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasField.get(options);

        // Assert: the map contains the expected alias pointing to the Dummy class
        assertNotNull("Permanent alias map should not be null", aliasMap);
        assertTrue("Alias map should contain the added alias", aliasMap.containsKey(alias));
        assertEquals("Alias should map to the correct class", Dummy.class, aliasMap.get(alias));
    }
}
