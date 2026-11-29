package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.ClassUtilities;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_51_SBTest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Prepare a fake alias map: class name -> alias
        Map<String, String> fakeAliasMap = new HashMap<>();
        fakeAliasMap.put("java.lang.String", "Str");

        // Mock static methods of MetaUtils and ClassUtilities
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
             MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {

            // MetaUtils.loadMapDefinition should return our fake map
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt"))
                    .thenReturn(fakeAliasMap);

            // ClassUtilities.getClassLoader can return the system class loader (no special handling needed)
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class))
                    .thenReturn(ClassLoader.getSystemClassLoader());

            // ClassUtilities.forName should resolve "java.lang.String" to String.class
            classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", ClassLoader.getSystemClassLoader()))
                    .thenReturn(String.class);

            // Create a mock AliasApplier to capture apply calls
            AliasApplier aliasApplier = mock(AliasApplier.class);

            // Invoke the method under test
            ReadOptionsBuilder.loadBaseAliasMappings(aliasApplier);

            // Verify that apply was called for the class and its 1‑, 2‑, 3‑dimensional array forms
            verify(aliasApplier).apply(String.class, "Str");
            verify(aliasApplier).apply(String[].class, "Str[]");
            verify(aliasApplier).apply(String[][].class, "Str[][]");
            verify(aliasApplier).apply(String[][][].class, "Str[][][]");

            // Ensure no other interactions occurred
            verifyNoMoreInteractions(aliasApplier);
        }
    }
}
