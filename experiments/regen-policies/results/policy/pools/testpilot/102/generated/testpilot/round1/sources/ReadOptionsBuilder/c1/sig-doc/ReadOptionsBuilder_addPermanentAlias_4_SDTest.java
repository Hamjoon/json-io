package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange
        Class<?> sourceClass = ArrayList.class;
        String alias = "MyList";

        // Act
        ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);

        // Use reflection to obtain the private static permanentAliases map
        Field field = ReadOptionsBuilder.class.getDeclaredField("permanentAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> permanentAliases = (Map<String, Class<?>>) field.get(null);

        try {
            // Assert that the alias was registered correctly
            assertNotNull("Permanent aliases map should not be null", permanentAliases);
            assertTrue("Alias should be present in permanent aliases", permanentAliases.containsKey(alias));
            assertEquals("Alias should map to the correct class", sourceClass, permanentAliases.get(alias));
        } finally {
            // Clean‑up: remove the test alias so it does not affect other tests
            permanentAliases.remove(alias);
        }
    }
}
