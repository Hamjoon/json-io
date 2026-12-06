package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SBTest {

    // Simple class used only for this test
    private static class SampleClass { }

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange
        Class<?> targetClass = SampleClass.class;
        String expectedAlias = "SampleAlias";

        // Obtain the internal map that stores permanent aliases.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test runs.
        aliasMap.remove(targetClass.getName());

        // Act
        WriteOptionsBuilder.addPermanentAlias(targetClass, expectedAlias);

        // Assert
        assertTrue("The alias map should contain an entry for the target class",
                aliasMap.containsKey(targetClass.getName()));
        assertEquals("The alias stored in the map should match the one supplied",
                expectedAlias, aliasMap.get(targetClass.getName()));

        // Clean‑up: remove the entry so other tests are not affected.
        aliasMap.remove(targetClass.getName());
    }
}
