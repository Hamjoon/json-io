package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_50_STest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Arrange: create a mock AliasApplier
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);

        // Act: invoke the static method that registers the base alias mappings
        ReadOptionsBuilder.loadBaseAliasMappings(applier);

        // Assert: verify that the applier was called with a few well‑known default aliases.
        // The exact set of aliases is defined in ReadOptionsBuilder; we check a representative subset.
        verify(applier).applyAlias("java.util.ArrayList", java.util.ArrayList.class);
        verify(applier).applyAlias("java.util.HashMap", java.util.HashMap.class);
        verify(applier).applyAlias("java.util.LinkedHashMap", java.util.LinkedHashMap.class);
        verify(applier).applyAlias("java.util.HashSet", java.util.HashSet.class);
        verify(applier).applyAlias("java.util.LinkedHashSet", java.util.LinkedHashSet.class);

        // Also ensure that at least one call was made (guard against the method being a no‑op)
        verify(applier, atLeastOnce()).applyAlias(anyString(), any(Class.class));
    }
}
