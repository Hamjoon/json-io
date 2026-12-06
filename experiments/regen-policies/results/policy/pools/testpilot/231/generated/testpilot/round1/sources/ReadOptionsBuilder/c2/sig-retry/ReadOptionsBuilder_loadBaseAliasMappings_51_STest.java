package com.cedarsoftware.io;

import com.cedarsoftware.util.io.AliasApplier;   // corrected import
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_51_STest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Arrange – create a mock AliasApplier that will record the calls made to it
        AliasApplier mockApplier = Mockito.mock(AliasApplier.class);

        // Act – invoke the static method under test
        ReadOptionsBuilder.loadBaseAliasMappings(mockApplier);

        // Capture the arguments passed to applyAlias(...)
        ArgumentCaptor<String> aliasCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
        Mockito.verify(mockApplier, Mockito.atLeastOnce())
               .applyAlias(aliasCaptor.capture(), classCaptor.capture());

        List<String> capturedAliases = aliasCaptor.getAllValues();
        List<Class<?>> capturedTypes   = classCaptor.getAllValues();

        // Build a map for easier verification of alias‑to‑type pairs
        Map<String, Class<?>> aliasMap = new HashMap<>();
        for (int i = 0; i < capturedAliases.size(); i++) {
            aliasMap.put(capturedAliases.get(i), capturedTypes.get(i));
        }

        // Assert – the base alias mappings must contain at least the following well‑known entries
        assertThat("Alias map should contain an entry for java.util.ArrayList",
                aliasMap, hasEntry(equalTo("java.util.ArrayList"), equalTo(java.util.ArrayList.class)));

        assertThat("Alias map should contain an entry for java.util.HashMap",
                aliasMap, hasEntry(equalTo("java.util.HashMap"), equalTo(java.util.HashMap.class)));

        // Additionally, ensure that a reasonable number of mappings were loaded (the library adds many)
        assertThat("At least 5 base alias mappings should be loaded", aliasMap.size(), greaterThanOrEqualTo(5));
    }
}
