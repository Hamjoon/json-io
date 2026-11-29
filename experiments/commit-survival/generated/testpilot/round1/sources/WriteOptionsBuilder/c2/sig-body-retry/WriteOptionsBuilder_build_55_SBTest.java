package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.util.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_build_55_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Create a builder and obtain its internal WriteOptions instance via reflection
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions internal = (WriteOptions) getDeclaredField(builder, "options");

        // Populate a few mutable collections on the internal WriteOptions
        Map<String, String> incMap = new HashMap<>();
        incMap.put("field1", "value1");
        setDeclaredField(internal, "includedFieldNames", incMap);

        Map<String, Accessor> nonStdMap = new HashMap<>();
        // using a dummy Accessor implementation (null is acceptable for this test)
        nonStdMap.put("dummy", null);
        setDeclaredField(internal, "nonStandardGetters", nonStdMap);

        Set<Class<?>> nonRefSet = new HashSet<>();
        nonRefSet.add(String.class);
        setDeclaredField(internal, "nonRefClasses", nonRefSet);

        // Build the options – this should wrap all collections as unmodifiable
        WriteOptions built = builder.build();

        // Verify that the collections are now unmodifiable
        // 1. includedFieldNames
        @SuppressWarnings("unchecked")
        Map builtIncMap = (Map) getDeclaredField(built, "includedFieldNames");
        assertTrue(builtIncMap.getClass().getName().contains("Unmodifiable"));
        try {
            builtIncMap.put("newKey", "newValue");
            fail("includedFieldNames should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }

        // 2. nonStandardGetters
        @SuppressWarnings("unchecked")
        Map builtNonStdMap = (Map) getDeclaredField(built, "nonStandardGetters");
        assertTrue(builtNonStdMap.getClass().getName().contains("Unmodifiable"));
        try {
            builtNonStdMap.put("another", null);
            fail("nonStandardGetters should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }

        // 3. nonRefClasses
        @SuppressWarnings("unchecked")
        Set builtNonRefSet = (Set) getDeclaredField(built, "nonRefClasses");
        assertTrue(builtNonRefSet.getClass().getName().contains("Unmodifiable"));
        try {
            builtNonRefSet.add(Integer.class);
            fail("nonRefClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) { }

        // Additional sanity check: the original mutable collections should still be mutable
        // (they were copied, not the same instance)
        incMap.put("extra", "value");
        assertTrue(incMap.containsKey("extra"));
    }

    // -------------------------------------------------------------------------
    // Helper reflection utilities
    // -------------------------------------------------------------------------

    private static Object getDeclaredField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setDeclaredField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}
