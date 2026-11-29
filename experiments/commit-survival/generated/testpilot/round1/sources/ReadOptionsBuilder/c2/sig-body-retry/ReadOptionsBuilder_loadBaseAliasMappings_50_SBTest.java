package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder.AliasApplier;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.MockedStatic;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_50_SBTest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Prepare a fake alias map as if it were read from config/aliases.txt
        Map<String, String> fakeAliasMap = new HashMap<>();
        fakeAliasMap.put("java.lang.String", "Str");

        // Mock static methods of MetaUtils and ClassUtilities
        try (MockedStatic<MetaUtils> metaMock = mockStatic(MetaUtils.class);
             MockedStatic<ClassUtilities> classUtilMock = mockStatic(ClassUtilities.class)) {

            // MetaUtils.loadMapDefinition should return our fake map
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt"))
                    .thenReturn(fakeAliasMap);

            // ClassUtilities.forName should resolve the class name to String.class
            classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any(ClassLoader.class)))
                    .thenReturn(String.class);

            // The getClassLoader call inside the method can return any ClassLoader; we don't care.
            classUtilMock.when(ClassUtilities::getClassLoader)
                    .thenReturn(Thread.currentThread().getContextClassLoader());

            // Create a mock AliasApplier to capture the apply calls
            AliasApplier aliasApplier = mock(AliasApplier.class);

            // Invoke the method under test
            ReadOptionsBuilder.loadBaseAliasMappings(aliasApplier);

            // Verify that the alias was applied to the class and its array forms
            verify(aliasApplier).apply(String.class, "Str");
            verify(aliasApplier).apply(String[].class, "Str[]");
            verify(aliasApplier).apply(String[][].class, "Str[][]");
            verify(aliasApplier).apply(String[][][].class, "Str[][][]");

            // Ensure no other interactions occurred
            verifyNoMoreInteractions(aliasApplier);
        }
    }
}
