package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_STest {

    // simple class used for aliasing
    public static class DummyClass { }

    @Test
    public void testAddPermanentAlias() throws Exception {
        // arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "DummyAlias";

        // act
        builder.addPermanentAlias(DummyClass.class, alias);

        // The builder stores the alias information in private fields.
        // We use reflection to verify that the alias was recorded correctly.

        // 1. Verify the alias -> class mapping
        Field aliasMapField = ReadOptionsBuilder.class.getDeclaredField("aliasMap");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(builder);
        assertNotNull("aliasMap should not be null", aliasMap);
        assertTrue("aliasMap should contain the added alias", aliasMap.containsKey(alias));
        assertEquals("aliasMap should map alias to the correct class",
                DummyClass.class, aliasMap.get(alias));

        // 2. Verify that the alias is also recorded as a permanent alias
        Field permanentAliasesField = ReadOptionsBuilder.class.getDeclaredField("permanentAliases");
        permanentAliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> permanentAliases = (Set<String>) permanentAliasesField.get(builder);
        assertNotNull("permanentAliases should not be null", permanentAliases);
        assertTrue("permanentAliases should contain the added alias", permanentAliases.contains(alias));
    }
}
