package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SDTest {

    @Test
    public void testAliasTypeNames() {
        // Prepare first map and builder
        Map<String, String> map1 = new HashMap<>();
        map1.put("java.util.Date", "MyDate");

        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call aliasTypeNames and verify fluent return
        ReadOptionsBuilder returned = builder.aliasTypeNames(map1);
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Build options and obtain the internal alias map via the public API
        ReadOptions options1 = builder.build();
        Map<String, String> internalMap = options1.getAliasTypeNames();

        // The internal map must contain the entry from map1
        assertEquals("Internal map should contain exactly one entry", 1, internalMap.size());
        assertEquals("MyDate", internalMap.get("java.util.Date"));

        // Modify the original map after the call – the builder must not be affected
        map1.put("java.lang.String", "MyString");
        // Re‑build to get a fresh snapshot (the builder's state must be unchanged)
        ReadOptions optionsAfterMutation = builder.build();
        Map<String, String> internalMapAfterMutation = optionsAfterMutation.getAliasTypeNames();

        assertEquals("Internal map must remain unchanged after original map is mutated", 1,
                internalMapAfterMutation.size());
        assertNull("Internal map must not contain the newly added entry", internalMapAfterMutation.get("java.lang.String"));

        // Prepare a second map and replace the alias map in the builder
        Map<String, String> map2 = new HashMap<>();
        map2.put("java.lang.Integer", "IntAlias");
        builder.aliasTypeNames(map2);

        // Build again and verify that the internal map now reflects the second map (and is a copy)
        ReadOptions options2 = builder.build();
        Map<String, String> internalMapAfterSecond = options2.getAliasTypeNames();

        assertEquals("Internal map should now contain exactly one entry from the second map", 1,
                internalMapAfterSecond.size());
        assertEquals("IntAlias", internalMapAfterSecond.get("java.lang.Integer"));
        assertNull("Old entry must no longer be present", internalMapAfterSecond.get("java.util.Date"));

        // Mutate the second map and ensure the builder's copy is still independent
        map2.put("java.lang.Long", "LongAlias");
        // Build once more to obtain the current snapshot (should be unchanged)
        ReadOptions optionsAfterSecondMutation = builder.build();
        Map<String, String> internalMapAfterSecondMutation = optionsAfterSecondMutation.getAliasTypeNames();

        assertEquals("Builder's internal map must stay independent of later mutations", 1,
                internalMapAfterSecondMutation.size());
        assertNull("Builder's internal map must not contain the newly added entry",
                internalMapAfterSecondMutation.get("java.lang.Long"));
    }
}
