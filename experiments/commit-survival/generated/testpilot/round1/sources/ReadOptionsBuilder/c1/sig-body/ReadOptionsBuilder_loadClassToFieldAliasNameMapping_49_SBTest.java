package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#loadClassToFieldAliasNameMapping(String)}.
 */
public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_49_SBTest {

    @Test
    public void testLoadClassToFieldAliasNameMapping() {
        // Prepare a fake definition map that MetaUtils.loadMapDefinition will return.
        Map<String, String> fakeDefinition = new HashMap<>();
        // Known class – java.lang.String
        fakeDefinition.put("java.lang.String", "fieldA:aliasA,fieldB:aliasB");
        // Unknown class – should be ignored
        fakeDefinition.put("com.example.DoesNotExist", "foo:bar");

        // Mock static methods
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {

            // MetaUtils.loadMapDefinition returns our fake map for any file name
            metaMock.when(() -> MetaUtils.loadMapDefinition(Mockito.anyString()))
                    .thenReturn(fakeDefinition);

            // ClassUtilities.forName returns String.class for the known name,
            // and null for the unknown name.
            classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", Mockito.any()))
                    .thenReturn(String.class);
            classUtilMock.when(() -> ClassUtilities.forName("com.example.DoesNotExist", Mockito.any()))
                    .thenReturn(null);

            // Call the method under test
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping("anyFileName");

            // Verify that the result contains an entry for String.class
            assertThat(result, hasKey(String.class));
            Map<String, String> stringMapping = result.get(String.class);
            assertNotNull(stringMapping);
            // Verify the field‑to‑alias mappings are correct
            assertThat(stringMapping, allOf(
                    hasEntry("fieldA", "aliasA"),
                    hasEntry("fieldB", "aliasB")
            ));

            // Verify that the unknown class was ignored
            assertThat(result.keySet(), not(hasItem(Mockito.<Class<?>>any())));
            assertThat(result.keySet(), not(hasItem(equalTo(Object.class)))); // just a sanity check
            assertThat(result.size(), is(1));
        }
    }
}
