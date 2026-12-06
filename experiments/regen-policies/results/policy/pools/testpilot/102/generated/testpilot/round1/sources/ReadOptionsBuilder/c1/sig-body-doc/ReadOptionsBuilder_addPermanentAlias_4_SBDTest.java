package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange – choose a class and an alias
        Class<?> sourceClass = java.util.ArrayList.class;
        String alias = "MyList";

        // Act – add the permanent alias
        ReadOptionsBuilder.addPermanentAlias(sourceClass, alias);

        // Assert – the internal map must contain the mapping
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias should be stored for the class name", alias, aliasMap.get(sourceClass.getName()));

        // Clean‑up – remove the entry so other tests are not affected
        aliasMap.remove(sourceClass.getName());
    }
}
