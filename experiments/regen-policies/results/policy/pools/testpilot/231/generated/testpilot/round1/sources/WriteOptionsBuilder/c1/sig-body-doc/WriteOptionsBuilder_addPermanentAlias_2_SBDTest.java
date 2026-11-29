package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SBDTest {

    // a dummy class used only for this test so we don't interfere with any real aliases
    private static class DummyClass {}

    /**
     * Verifies that {@link WriteOptionsBuilder#addPermanentAlias(Class, String)} stores the alias
     * in the internal static map that backs permanent aliases.
     */
    @Test
    public void testAddPermanentAlias() throws Exception {
        // arrange
        Class<?> clazz = DummyClass.class;
        String alias = "DummyAlias";

        // obtain the private static map that holds permanent alias mappings
        Map<String, String> baseAliasMap = getBaseAliasMap();

        // make sure the map is clean for our test class (avoid false positives from previous runs)
        baseAliasMap.remove(clazz.getName());

        // act
        WriteOptionsBuilder.addPermanentAlias(clazz, alias);

        // assert
        assertTrue("Permanent alias map should contain the test class name",
                baseAliasMap.containsKey(clazz.getName()));
        assertEquals("Alias value should match the one supplied to addPermanentAlias",
                alias, baseAliasMap.get(clazz.getName()));

        // cleanup – remove the entry so other tests are not affected
        baseAliasMap.remove(clazz.getName());
    }

    /**
     * Uses reflection to fetch the private static {@code BASE_ALIAS_MAPPINGS} field from
     * {@link WriteOptionsBuilder}. The field is a {@code Map<String,String>} where the key is the
     * fully‑qualified class name and the value is the alias.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getBaseAliasMap() throws Exception {
        Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        return (Map<String, String>) field.get(null);
    }
}
