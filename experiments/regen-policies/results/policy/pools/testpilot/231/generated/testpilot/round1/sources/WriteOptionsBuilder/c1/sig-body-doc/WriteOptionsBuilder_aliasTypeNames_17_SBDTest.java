package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // --------------------------------------------------------------------
        // 1. Verify that the supplied map is copied into the builder's internal
        //    alias map and that later changes to the original map do NOT affect
        //    the builder.
        // --------------------------------------------------------------------
        Map<String, String> source = new HashMap<>();
        source.put("java.util.ArrayList", "AL");
        source.put("java.util.HashMap", "HM");

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeNames(source);

        // The internal map is private; obtain it via reflection.
        Field typeAliasesField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        typeAliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internal = (Map<String, String>) typeAliasesField.get(builder);

        // The internal map should contain exactly the entries we supplied.
        assertEquals("Builder should contain a copy of the supplied aliases", source, internal);

        // Mutate the original map and ensure the builder's copy is unchanged.
        source.put("java.util.LinkedList", "LL");
        assertFalse("Builder's alias map must not reflect changes made to the original map after aliasing",
                internal.containsKey("java.util.LinkedList"));

        // --------------------------------------------------------------------
        // 2. Verify that duplicate alias values are rejected (addUniqueAlias
        //    throws IllegalArgumentException for a duplicate alias name).
        // --------------------------------------------------------------------
        Map<String, String> duplicateAliases = new HashMap<>();
        duplicateAliases.put("java.util.ArrayList", "DUP");
        duplicateAliases.put("java.util.HashMap", "DUP"); // same alias as above

        try {
            new WriteOptionsBuilder().aliasTypeNames(duplicateAliases);
            fail("Expected IllegalArgumentException because two different class names share the same alias");
        } catch (IllegalArgumentException expected) {
            // Expected path – the builder should reject duplicate alias names.
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("duplicate"));
        }
    }
}
