package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_14_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of aliases using values that are *not* already present in the library's defaults
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "ALIAS_ARRAYLIST");
        original.put("java.util.HashMap", "ALIAS_HASHMAP");

        // Create the builder and invoke aliasTypeNames
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeNames(original);

        // The method must return the same builder instance for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Access the internal map that stores the aliases (field name may differ between versions)
        Field aliasField;
        try {
            aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        } catch (NoSuchFieldException e) {
            // Fallback to an alternative name used in older releases
            aliasField = WriteOptionsBuilder.class.getDeclaredField("aliases");
        }
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internal = (Map<String, String>) aliasField.get(builder);

        // Verify that the internal map contains exactly the entries supplied
        assertEquals("Internal alias map should contain the same number of entries as the original",
                original.size(), internal.size());
        assertTrue("Internal alias map should contain entry for ArrayList",
                internal.containsKey("java.util.ArrayList") &&
                "ALIAS_ARRAYLIST".equals(internal.get("java.util.ArrayList")));
        assertTrue("Internal alias map should contain entry for HashMap",
                internal.containsKey("java.util.HashMap") &&
                "ALIAS_HASHMAP".equals(internal.get("java.util.HashMap")));

        // Modify the original map after the call and ensure the builder's map is unchanged (defensive copy)
        original.put("java.lang.String", "ALIAS_STRING");
        assertFalse("Internal alias map must not reflect changes made to the original map after the call",
                internal.containsKey("java.lang.String"));
        assertEquals("Internal alias map size must remain unchanged after original map mutation",
                2, internal.size());
    }
}
