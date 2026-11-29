package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare first map and builder
        Map<String, String> map1 = new HashMap<>();
        map1.put("java.util.Date", "MyDate");

        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Call aliasTypeNames and verify fluent return
        ReadOptionsBuilder returned = builder.aliasTypeNames(map1);
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that the builder stores
        Field field = ReadOptionsBuilder.class.getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(builder);

        // The internal map must contain the entry from map1
        assertEquals("Internal map should contain exactly one entry", 1, internalMap.size());
        assertEquals("MyDate", internalMap.get("java.util.Date"));

        // Modify the original map after the call – the builder must not be affected
        map1.put("java.lang.String", "MyString");
        assertEquals("Internal map must remain unchanged after original map is mutated", 1, internalMap.size());
        assertNull("Internal map must not contain the newly added entry", internalMap.get("java.lang.String"));

        // Prepare a second map and replace the alias map in the builder
        Map<String, String> map2 = new HashMap<>();
        map2.put("java.lang.Integer", "IntAlias");
        builder.aliasTypeNames(map2);

        // Verify that the internal map now reflects the second map (and is a copy)
        @SuppressWarnings("unchecked")
        Map<String, String> internalMapAfterSecond = (Map<String, String>) field.get(builder);
        assertEquals("Internal map should now contain exactly one entry from the second map", 1, internalMapAfterSecond.size());
        assertEquals("IntAlias", internalMapAfterSecond.get("java.lang.Integer"));
        assertNull("Old entry must no longer be present", internalMapAfterSecond.get("java.util.Date"));

        // Mutate the second map and ensure the builder's copy is still independent
        map2.put("java.lang.Long", "LongAlias");
        assertEquals("Builder's internal map must stay independent of later mutations", 1, internalMapAfterSecond.size());
        assertNull("Builder's internal map must not contain the newly added entry", internalMapAfterSecond.get("java.lang.Long"));
    }
}
