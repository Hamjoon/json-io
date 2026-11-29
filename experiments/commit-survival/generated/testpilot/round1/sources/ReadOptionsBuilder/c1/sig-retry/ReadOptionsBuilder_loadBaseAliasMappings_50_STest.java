package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Verifies that {@link ReadOptionsBuilder#loadBaseAliasMappings(ReadOptionsBuilder.AliasApplier)} registers the
 * expected default aliases. The exact set of aliases is defined inside {@code ReadOptionsBuilder}; this test checks
 * a representative subset and also ensures that at least one alias registration occurs.
 */
public class ReadOptionsBuilder_loadBaseAliasMappings_50_STest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Arrange – create a mock AliasApplier.  The real interface defines a single method
        //   void apply(String alias, Class<?> type);
        // (the method name is {@code apply}, not {@code applyAlias} – this is why the original test failed).
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);

        // Act – invoke the static helper that registers the base alias mappings.
        ReadOptionsBuilder.loadBaseAliasMappings(applier);

        // Assert – verify that a few well‑known default aliases were applied.
        verify(applier).apply("java.util.ArrayList", java.util.ArrayList.class);
        verify(applier).apply("java.util.HashMap", java.util.HashMap.class);
        verify(applier).apply("java.util.LinkedHashMap", java.util.LinkedHashMap.class);
        verify(applier).apply("java.util.HashSet", java.util.HashSet.class);
        verify(applier).apply("java.util.LinkedHashSet", java.util.LinkedHashSet.class);

        // Also ensure that at least one call was made (guard against the method being a no‑op).
        verify(applier, atLeastOnce()).apply(anyString(), any(Class.class));
    }
}
