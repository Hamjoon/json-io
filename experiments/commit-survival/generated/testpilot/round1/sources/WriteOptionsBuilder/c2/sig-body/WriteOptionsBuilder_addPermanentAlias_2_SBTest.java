package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SBTest {

    // Simple test class used for aliasing
    private static class TestBean {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        // Ensure a clean state before the test
        aliasMap.clear();

        // First alias addition
        WriteOptionsBuilder.addPermanentAlias(TestBean.class, "firstAlias");
        assertTrue("Alias map should contain the class name after first addition",
                aliasMap.containsKey(TestBean.class.getName()));
        assertEquals("firstAlias", aliasMap.get(TestBean.class.getName()));

        // Adding a second alias for the same class should replace the previous one
        WriteOptionsBuilder.addPermanentAlias(TestBean.class, "secondAlias");
        assertEquals("secondAlias", aliasMap.get(TestBean.class.getName()));
        // The map size should still be 1 because the key is the same
        assertEquals(1, aliasMap.size());
    }
}
