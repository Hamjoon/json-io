package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.AliasApplier;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_51_SBTest {

    /**
     * Tests that {@link ReadOptionsBuilder#loadBaseAliasMappings(AliasApplier)} correctly
     * registers aliases for a class and its 1‑, 2‑ and 3‑dimensional array forms,
     * and that it silently skips entries whose class cannot be loaded.
     */
    @Test
    public void testLoadBaseAliasMappings() {
        // --- arrange ---------------------------------------------------------
        // map that will be returned by the static MetaUtils.loadMapDefinition(...)
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.String", "Str");
        aliasMap.put("java.util.Date", "Dt");
        // a class that does not exist – should be ignored
        aliasMap.put("non.existent.Foo", "FooAlias");

        // a simple AliasApplier that records every apply() call
        TestAliasApplier applier = new TestAliasApplier();

        // mock the static MetaUtils method
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt"))
                  .thenReturn(aliasMap);

            // --- act -----------------------------------------------------------
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
        }

        // --- assert ----------------------------------------------------------
        // Build the list of expected calls (order is not important)
        List<Call> expected = new ArrayList<>();

        // java.lang.String and its array forms
        addExpectedCalls(expected, String.class, "Str");

        // java.util.Date and its array forms
        addExpectedCalls(expected, java.util.Date.class, "Dt");

        // Verify that the number of recorded calls matches expectations
        assertEquals("Unexpected number of alias applications", expected.size(), applier.calls.size());

        // Verify that each expected call is present in the recorded list
        for (Call exp : expected) {
            assertTrue("Missing expected alias application: " + exp,
                    applier.calls.contains(exp));
        }

        // Verify that the non‑existent class produced no calls
        for (Call call : applier.calls) {
            assertNotEquals("Alias applied for a class that should not exist",
                    "FooAlias", call.alias);
        }
    }

    // -----------------------------------------------------------------------
    // Helper methods and types
    // -----------------------------------------------------------------------

    /**
     * Adds the four expected alias applications for a class:
     * the class itself, and its 1‑, 2‑ and 3‑dimensional array versions.
     */
    private static void addExpectedCalls(List<Call> list, Class<?> clazz, String alias) {
        // plain class
        list.add(new Call(clazz, alias));

        // 1‑dimensional array
        Class<?> a1 = Array.newInstance(clazz, 0).getClass();
        list.add(new Call(a1, alias + "[]"));

        // 2‑dimensional array
        Class<?> a2 = Array.newInstance(a1, 0).getClass();
        list.add(new Call(a2, alias + "[][]"));

        // 3‑dimensional array
        Class<?> a3 = Array.newInstance(a2, 0).getClass();
        list.add(new Call(a3, alias + "[][][]"));
    }

    /**
     * Simple implementation of AliasApplier that records every call.
     */
    static class TestAliasApplier implements AliasApplier {
        final List<Call> calls = new ArrayList<>();

        @Override
        public void apply(Class<?> clazz, String alias) {
            calls.add(new Call(clazz, alias));
        }
    }

    /**
     * Value object representing a single apply() invocation.
     */
    static class Call {
        final Class<?> clazz;
        final String alias;

        Call(Class<?> clazz, String alias) {
            this.clazz = clazz;
            this.alias = alias;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Call)) return false;
            Call other = (Call) o;
            return clazz.equals(other.clazz) && alias.equals(other.alias);
        }

        @Override
        public int hashCode() {
            int result = clazz.hashCode();
            result = 31 * result + alias.hashCode();
            return result;
        }

        @Override
        public String toString() {
            return clazz.getName() + " -> \"" + alias + "\"";
        }
    }
}
