package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange: choose a class and an alias
        Class<?> sourceClass = java.util.ArrayList.class;
        String alias = "ArrayListAlias";

        // Act: add the permanent alias
        ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);

        // Use reflection to obtain the private static map that stores the aliases
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Assert: the map contains the expected entry
        assertTrue("Alias map should contain the source class name",
                aliasMap.containsKey(sourceClass.getName()));
        assertEquals("Alias map should map the source class name to the provided alias",
                alias, aliasMap.get(sourceClass.getName()));

        // Clean‑up: remove the entry so it does not affect other tests
        aliasMap.remove(sourceClass.getName());
    }
}
