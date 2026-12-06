package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBDTest {

    @Test
    public void testAliasTypeNames() {
        // ----- Normal usage -------------------------------------------------
        Map<String, String> source = new HashMap<>();
        source.put("java.util.ArrayList", "Array");
        source.put("java.lang.String", "Str");

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(source);

        // Change the original map after the call – the builder must have copied it.
        source.put("java.util.HashMap", "Map");

        ReadOptions options = builder.build();
        Map<String, String> aliasMap = options.getAliasMap();

        // The alias map should contain exactly the two entries supplied before the change.
        assertEquals("Alias map should contain exactly two entries", 2, aliasMap.size());
        assertEquals("Array", aliasMap.get("java.util.ArrayList"));
        assertEquals("Str", aliasMap.get("java.lang.String"));
        assertNull("Alias map must not contain entry added to the original map after the call",
                aliasMap.get("java.util.HashMap"));

        // ----- Duplicate alias detection ------------------------------------
        Map<String, String> duplicate = new HashMap<>();
        duplicate.put("java.util.ArrayList", "Dup");
        duplicate.put("java.lang.String", "Dup"); // same alias for a different class

        try {
            new ReadOptionsBuilder().aliasTypeNames(duplicate);
            fail("Expected IllegalArgumentException because duplicate alias values are not allowed");
        } catch (IllegalArgumentException expected) {
            // Expected path – the builder should reject duplicate alias names.
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("duplicate"));
        }
    }
}
