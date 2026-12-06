package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.assertEquals;

public class ReadOptionsBuilder_addPermanentAlias_4_SBDTest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Use a class that is unlikely to be used elsewhere in the test suite
        Class<?> testClass = ReadOptionsBuilder_addPermanentAlias_4_SBDTest.class;
        String alias = "TestAlias";

        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state for the test
        aliasMap.clear();

        // Call the method under test
        ReadOptionsBuilder.addPermanentAlias(testClass, alias);

        // Verify that the alias was added correctly
        assertEquals("Alias should be stored for the class name",
                alias, aliasMap.get(testClass.getName()));
    }
}
