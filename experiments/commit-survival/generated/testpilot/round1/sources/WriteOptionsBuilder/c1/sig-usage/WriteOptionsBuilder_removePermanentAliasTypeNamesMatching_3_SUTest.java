package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_removePermanentAliasTypeNamesMatching_3_SUTest {

    @Test
    public void testRemovePermanentAliasTypeNamesMatching() throws Exception {
        // -----------------------------------------------------------------
        // Obtain the private static Set that holds the permanent alias names
        // -----------------------------------------------------------------
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_ALIAS_TYPE_NAMES");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> aliasSet = (Set<String>) aliasField.get(null);

        // Ensure a clean start for the test
        aliasSet.clear();

        // --------------------------------------------------------------
        // Populate the set with a few entries (some that should be removed)
        // --------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAliasTypeName("com.mycompany.Foo");
        WriteOptionsBuilder.addPermanentAliasTypeName("com.mycompany.bar.Baz");
        WriteOptionsBuilder.addPermanentAliasTypeName("org.other.Test");

        // Verify the set contains the three entries we just added
        assertThat(aliasSet, containsInAnyOrder(
                "com.mycompany.Foo",
                "com.mycompany.bar.Baz",
                "org.other.Test"));

        // --------------------------------------------------------------
        // Invoke the method under test – remove all aliases that match the pattern
        // --------------------------------------------------------------
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("com.mycompany.*");

        // --------------------------------------------------------------
        // Validate that only the non‑matching entry remains
        // --------------------------------------------------------------
        assertThat(aliasSet, hasSize(1));
        assertThat(aliasSet, contains("org.other.Test"));

        // --------------------------------------------------------------
        // Call the method again with a pattern that matches nothing – set should stay unchanged
        // --------------------------------------------------------------
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("non.existent.*");
        assertThat(aliasSet, hasSize(1));
        assertThat(aliasSet, contains("org.other.Test"));
    }
}
