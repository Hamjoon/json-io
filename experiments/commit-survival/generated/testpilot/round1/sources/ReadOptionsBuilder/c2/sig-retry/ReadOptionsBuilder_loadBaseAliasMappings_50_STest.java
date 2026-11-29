package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_50_STest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Arrange – create a mock AliasApplier
        ReadOptionsBuilder.AliasApplier aliasApplier = Mockito.mock(ReadOptionsBuilder.AliasApplier.class);

        // Act – invoke the static method that registers the base aliases
        ReadOptionsBuilder.loadBaseAliasMappings(aliasApplier);

        // Assert – capture all calls to the mock and verify expected mappings
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
        ArgumentCaptor<String> aliasCaptor = ArgumentCaptor.forClass(String.class);

        // The method should have called apply at least once for each base alias.
        // Note: the apply method signature is apply(Class<?> clazz, String alias)
        Mockito.verify(aliasApplier, Mockito.atLeastOnce()).apply(classCaptor.capture(), aliasCaptor.capture());

        List<Class<?>> capturedClasses = classCaptor.getAllValues();
        List<String> capturedAliases = aliasCaptor.getAllValues();

        // Build a map from alias -> class for easier assertions
        Map<String, Class<?>> aliasMap = new HashMap<>();
        for (int i = 0; i < capturedAliases.size(); i++) {
            aliasMap.put(capturedAliases.get(i), capturedClasses.get(i));
        }

        // Verify a representative subset of the default alias mappings
        assertEquals(java.util.ArrayList.class, aliasMap.get("ArrayList"));
        assertEquals(java.util.HashMap.class, aliasMap.get("HashMap"));
        assertEquals(java.util.LinkedHashMap.class, aliasMap.get("LinkedHashMap"));
        assertEquals(java.util.HashSet.class, aliasMap.get("HashSet"));
        assertEquals(java.util.LinkedHashSet.class, aliasMap.get("LinkedHashSet"));
        assertEquals(java.lang.String.class, aliasMap.get("String"));
        assertEquals(java.lang.Integer.class, aliasMap.get("Integer"));
        assertEquals(java.math.BigDecimal.class, aliasMap.get("BigDecimal"));
        assertEquals(java.util.Date.class, aliasMap.get("Date"));
        assertEquals(java.util.UUID.class, aliasMap.get("UUID"));

        // Ensure that a reasonable number of aliases were registered (the exact count may change in future versions)
        assertTrue("Expected at least 10 base alias mappings", aliasMap.size() >= 10);
    }
}
