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

    @Test
    public void testLoadClassToFieldAliasNameMapping() {
        // Prepare a mock definition map that MetaUtils.loadMapDefinition will return.
        Map<String, String> mockDefinition = new HashMap<>();
        // A valid class name that exists in the JVM.
        mockDefinition.put("java.lang.String", "field1:alias1,field2:alias2");
        // An invalid class name – should be ignored by the method under test.
        mockDefinition.put("com.nonexistent.Foo", "a:b");

        // Mock the static call to MetaUtils.loadMapDefinition(...)
        try (MockedStatic<MetaUtils> mockedMeta = Mockito.mockStatic(MetaUtils.class)) {
            mockedMeta.when(() -> MetaUtils.loadMapDefinition(Mockito.anyString()))
                      .thenReturn(mockDefinition);

            // Invoke the method under test.
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping("anyFileName");

            // Verify the result contains the mapping for java.lang.String only.
            assertNotNull("Result map should not be null", result);
            assertTrue("Result should contain mapping for java.lang.String",
                    result.containsKey(String.class));
            assertEquals("Result should contain exactly one class mapping",
                    1, result.size());

            Map<String, String> stringMapping = result.get(String.class);
            assertNotNull("Inner mapping for String should not be null", stringMapping);
            assertEquals("Inner mapping should contain two entries", 2, stringMapping.size());
            assertEquals("Alias for field1 should be alias1", "alias1", stringMapping.get("field1"));
            assertEquals("Alias for field2 should be alias2", "alias2", stringMapping.get("field2"));
        }
    }
}
