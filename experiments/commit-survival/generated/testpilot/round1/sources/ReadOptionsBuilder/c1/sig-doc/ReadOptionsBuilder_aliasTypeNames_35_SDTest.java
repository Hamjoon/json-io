package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "MyList");

        // Create a builder and invoke aliasTypeNames(...)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // The method should return the same builder instance for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Change the original map after the call – the builder must not see this change
        original.put("java.util.HashMap", "MyMap");

        // Use reflection to obtain the private field that stores the alias map
        Field field = ReadOptionsBuilder.class.getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(builder);

        // The internal map should contain only the entry that existed at the time of the call
        assertEquals("Internal alias map should contain exactly one entry", 1, internalMap.size());
        assertTrue("Internal map should contain the original key",
                internalMap.containsKey("java.util.ArrayList"));
        assertEquals("Internal map should map to the original alias value",
                "MyList", internalMap.get("java.util.ArrayList"));

        // The newly added entry to the original map must not be present in the builder's map
        assertFalse("Internal map must not contain entries added after the call",
                internalMap.containsKey("java.util.HashMap"));
    }
}
