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

        // -----------------------------------------------------------------
        // The ReadOptionsBuilder does not keep the alias information itself.
        // It delegates to an internal ReadOptions instance (field name: "options").
        // The test therefore needs to reach into that inner object to verify the
        // state.
        // -----------------------------------------------------------------

        // 1. Obtain the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);
        assertNotNull("ReadOptions instance should not be null", readOptions);

        // 2. Verify the alias -> class mapping inside ReadOptions
        Field aliasMapField = readOptions.getClass().getDeclaredField("aliasMap");
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> aliasMap = (Map<String, Class<?>>) aliasMapField.get(readOptions);
        assertNotNull("aliasMap should not be null", aliasMap);
        assertTrue("aliasMap should contain the added alias", aliasMap.containsKey(alias));
        assertEquals("aliasMap should map alias to the correct class",
                DummyClass.class, aliasMap.get(alias));

        // 3. Verify that the alias is also recorded as a permanent alias
        Field permanentAliasesField = readOptions.getClass().getDeclaredField("permanentAliases");
        permanentAliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> permanentAliases = (Set<String>) permanentAliasesField.get(readOptions);
        assertNotNull("permanentAliases should not be null", permanentAliases);
        assertTrue("permanentAliases should contain the added alias", permanentAliases.contains(alias));
    }
}
