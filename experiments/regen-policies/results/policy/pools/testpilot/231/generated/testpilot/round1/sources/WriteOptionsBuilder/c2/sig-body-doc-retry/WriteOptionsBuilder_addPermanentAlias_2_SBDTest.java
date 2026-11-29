package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SBDTest {

    /**
     * Verify that {@code WriteOptionsBuilder.addPermanentAlias(Class<?>,String)} stores the alias in the
     * internal static alias map and that a newly created {@code WriteOptionsBuilder} (and its resulting
     * {@code WriteOptions}) sees the alias.
     */
    @Test
    public void testAddPermanentAlias() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a dummy class to use for the alias test
        class Dummy {}

        // obtain the private static BASE_ALIAS_MAPPINGS field via reflection
        Field baseMapField = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        baseMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> baseMap = (Map<String, String>) baseMapField.get(null);

        // make sure the map is clean for our Dummy class (in case another test polluted it)
        baseMap.remove(Dummy.class.getName());

        // sanity check: the map should not contain our entry yet
        assertFalse("Pre‑condition failed: map already contains alias for Dummy",
                baseMap.containsKey(Dummy.class.getName()));

        // ----- act -----------------------------------------------------------
        // add a permanent alias
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "DummyAlias");

        // ----- assert --------------------------------------------------------
        // 1. the static map now contains the alias
        assertTrue("BASE_ALIAS_MAPPINGS should contain the new alias",
                baseMap.containsKey(Dummy.class.getName()));
        assertEquals("Alias value stored in BASE_ALIAS_MAPPINGS is incorrect",
                "DummyAlias", baseMap.get(Dummy.class.getName()));

        // 2. a fresh WriteOptionsBuilder sees the alias
        //    (the builder copies the static map into its instance state)
        WriteOptionsBuilder builder;
        // try the typical static factory method first; fall back to a public constructor
        try {
            Method builderFactory = WriteOptionsBuilder.class.getDeclaredMethod("builder");
            builder = (WriteOptionsBuilder) builderFactory.invoke(null);
        } catch (NoSuchMethodException e) {
            builder = new WriteOptionsBuilder();
        }

        // Build the WriteOptions object
        Object writeOptions = builder.build();

        // The WriteOptions implementation does not expose a public getAliasMap() method.
        // Use reflection to obtain the (possibly non‑public) method or field.
        Map<String, String> instanceMap;
        try {
            // First try a method named getAliasMap (may be private/protected)
            Method getAliasMap = writeOptions.getClass().getDeclaredMethod("getAliasMap");
            getAliasMap.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> map = (Map<String, String>) getAliasMap.invoke(writeOptions);
            instanceMap = map;
        } catch (NoSuchMethodException nsme) {
            // Fall back to a field named aliasMap
            Field aliasField = writeOptions.getClass().getDeclaredField("aliasMap");
            aliasField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> map = (Map<String, String>) aliasField.get(writeOptions);
            instanceMap = map;
        }

        assertNotNull("WriteOptions alias map is null", instanceMap);
        assertTrue("Instance alias map should contain the permanent alias",
                instanceMap.containsKey(Dummy.class.getName()));
        assertEquals("Instance alias map contains wrong alias value",
                "DummyAlias", instanceMap.get(Dummy.class.getName()));

        // ----- cleanup -------------------------------------------------------
        // remove the test entry so it does not affect other tests
        baseMap.remove(Dummy.class.getName());
    }
}
