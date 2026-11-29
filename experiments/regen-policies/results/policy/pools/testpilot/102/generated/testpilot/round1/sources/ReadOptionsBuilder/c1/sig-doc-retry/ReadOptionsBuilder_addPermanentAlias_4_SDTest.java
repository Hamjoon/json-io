package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange
        Class<?> sourceClass = java.util.ArrayList.class;
        String alias = "MyList";

        // Act
        ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);

        // Use reflection to obtain the private static map that holds permanent aliases.
        // The exact field name may differ between library versions, so we locate the first
        // static field of type Map<String, Class<?>>.
        Field permanentAliasesField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                permanentAliasesField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent aliases map field via reflection", permanentAliasesField);
        permanentAliasesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, Class<?>> permanentAliases = (Map<String, Class<?>>) permanentAliasesField.get(null);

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
