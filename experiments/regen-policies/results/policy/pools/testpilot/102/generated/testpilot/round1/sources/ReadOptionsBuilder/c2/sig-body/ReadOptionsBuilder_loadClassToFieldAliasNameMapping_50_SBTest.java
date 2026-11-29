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

    // Simple class used for the mapping test
    public static class TestClass {
        // no fields needed
    }

    @Test
    public void testLoadClassToFieldAliasNameMapping() {
        // Prepare a fake map definition that MetaUtils.loadMapDefinition would return.
        // The key is the fully‑qualified name of TestClass, the value is a comma‑separated
        // list of field:alias pairs.
        Map<String, String> fakeDefinition = new HashMap<>();
        fakeDefinition.put(TestClass.class.getName(), "fieldOne:aliasOne,fieldTwo:aliasTwo");

        // Mock the static MetaUtils.loadMapDefinition method to return our fake definition.
        try (MockedStatic<MetaUtils> mockedMeta = Mockito.mockStatic(MetaUtils.class)) {
            mockedMeta.when(() -> MetaUtils.loadMapDefinition(Mockito.anyString()))
                      .thenReturn(fakeDefinition);

            // Call the method under test.
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping("anyFileName");

            // Verify the result is not null and contains exactly one entry for TestClass.
            assertNotNull("Result map should not be null", result);
            assertEquals("Result map should contain exactly one class entry", 1, result.size());

            Map<String, String> classMapping = result.get(TestClass.class);
            assertNotNull("Mapping for TestClass should be present", classMapping);
            assertEquals("Mapping should contain two field aliases", 2, classMapping.size());

            // Verify each field -> alias mapping.
            assertEquals("aliasOne", classMapping.get("fieldOne"));
            assertEquals("aliasTwo", classMapping.get("fieldTwo"));
        }
    }
}
