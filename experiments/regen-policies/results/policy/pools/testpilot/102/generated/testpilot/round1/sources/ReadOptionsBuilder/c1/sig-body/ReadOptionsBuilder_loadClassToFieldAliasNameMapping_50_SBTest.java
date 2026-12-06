package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_SBTest {

    // a dummy class used only for the test – its fully‑qualified name will be placed in the mock map
    public static class DummyClass {
        // no fields needed; the test only cares about the class object itself
    }

    @Test
    public void testLoadClassToFieldAliasNameMapping() {
        // ------------------------------------------------------------
        // 1. Prepare the mock data that MetaUtils.loadMapDefinition will return
        // ------------------------------------------------------------
        String fileName = "dummyFileName";
        Map<String, String> mockDefinition = new HashMap<>();
        // key = fully‑qualified class name, value = comma‑separated field:alias pairs
        mockDefinition.put(
                DummyClass.class.getName(),
                "fieldOne:aliasOne,fieldTwo:aliasTwo"
        );

        // ------------------------------------------------------------
        // 2. Mock the static MetaUtils.loadMapDefinition method
        // ------------------------------------------------------------
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition(fileName))
                    .thenReturn(mockDefinition);

            // ------------------------------------------------------------
            // 3. Call the method under test
            // ------------------------------------------------------------
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping(fileName);

            // ------------------------------------------------------------
            // 4. Verify the result
            // ------------------------------------------------------------
            assertNotNull("Result map must not be null", result);
            assertEquals("Result map must contain exactly one entry", 1, result.size());

            Map<String, String> fieldMap = result.get(DummyClass.class);
            assertNotNull("Field map for DummyClass must not be null", fieldMap);
            assertEquals("Field map must contain two entries", 2, fieldMap.size());
            assertEquals("aliasOne", fieldMap.get("fieldOne"));
            assertEquals("aliasTwo", fieldMap.get("fieldTwo"));
        }
    }
}
