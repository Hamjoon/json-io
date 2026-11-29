package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_49_SBTest {

    // a dummy class used for the mapping test
    public static class Dummy {
        public String field1;
        public int field2;
    }

    @Test
    public void testLoadClassToFieldAliasNameMapping() {
        // Prepare the fake map that MetaUtils.loadMapDefinition would return.
        // Key = fully‑qualified class name, Value = comma‑separated field:alias pairs.
        String dummyClassName = Dummy.class.getName();
        String mappingString = "field1:aliasOne,field2:aliasTwo";

        Map<String, String> metaMap = new HashMap<>();
        metaMap.put(dummyClassName, mappingString);

        // Mock the static MetaUtils.loadMapDefinition method to return our prepared map.
        try (MockedStatic<MetaUtils> mockedMeta = Mockito.mockStatic(MetaUtils.class)) {
            mockedMeta.when(() -> MetaUtils.loadMapDefinition(Mockito.anyString()))
                      .thenReturn(metaMap);

            // Call the method under test.
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping("anyFileName");

            // Verify that the result contains an entry for Dummy.class
            assertNotNull("Result map should not be null", result);
            assertTrue("Result should contain Dummy class as a key",
                    result.containsKey(Dummy.class));

            // Verify the inner mapping for the Dummy class.
            Map<String, String> fieldMap = result.get(Dummy.class);
            assertNotNull("Field map for Dummy should not be null", fieldMap);
            assertEquals("aliasOne", fieldMap.get("field1"));
            assertEquals("aliasTwo", fieldMap.get("field2"));
            assertEquals("Field map should contain exactly 2 entries", 2, fieldMap.size());
        }
    }
}
