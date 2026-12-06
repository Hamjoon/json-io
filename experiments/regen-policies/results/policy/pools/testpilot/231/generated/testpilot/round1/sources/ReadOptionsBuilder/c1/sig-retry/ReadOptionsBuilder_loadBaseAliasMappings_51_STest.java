package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder.AliasApplier;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

/**
 * Tests the static method {@code ReadOptionsBuilder.loadBaseAliasMappings(AliasApplier)}.
 * The method should register a set of default class‑alias pairs with the supplied {@link AliasApplier}.
 */
public class ReadOptionsBuilder_loadBaseAliasMappings_51_STest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Arrange – create a mock AliasApplier that will record the calls made to it.
        AliasApplier mockApplier = Mockito.mock(AliasApplier.class);

        // Act – invoke the method under test.
        ReadOptionsBuilder.loadBaseAliasMappings(mockApplier);

        // Assert – verify that a few well‑known base aliases have been applied.
        // The exact set of aliases is defined inside ReadOptionsBuilder; we check a representative subset.
        verify(mockApplier, atLeastOnce()).apply("java.util.ArrayList", ArrayList.class);
        verify(mockApplier, atLeastOnce()).apply("java.util.HashMap", HashMap.class);

        // Additional sanity check: at least one alias should have been registered.
        // This guards against the method becoming a no‑op in future changes.
        verify(mockApplier, atLeast(1)).apply(anyString(), any());
    }
}
