package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder.AliasApplier;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadBaseAliasMappings_51_STest {

    @Test
    public void testLoadBaseAliasMappings() {
        // Arrange: create a mock AliasApplier that will capture the alias registrations
        AliasApplier aliasApplier = Mockito.mock(AliasApplier.class);

        // Act: invoke the static method that loads the base alias mappings
        ReadOptionsBuilder.loadBaseAliasMappings(aliasApplier);

        // Assert: capture all calls to applyAlias and verify expected mappings are present
        ArgumentCaptor<String> aliasCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);

        // Verify that applyAlias was called at least once and capture the arguments
        Mockito.verify(aliasApplier, Mockito.atLeastOnce())
               .applyAlias(aliasCaptor.capture(), classCaptor.capture());

        // Build a simple map from the captured arguments for easy lookup
        boolean containsArrayList = false;
        for (int i = 0; i < aliasCaptor.getAllValues().size(); i++) {
            String alias = aliasCaptor.getAllValues().get(i);
            Class<?> clazz = classCaptor.getAllValues().get(i);
            if ("java.util.ArrayList".equals(alias) && ArrayList.class.equals(clazz)) {
                containsArrayList = true;
                break;
            }
        }

        // The base alias mappings must include the ArrayList alias
        assertTrue("Base alias mappings should contain java.util.ArrayList -> ArrayList", containsArrayList);

        // Additionally, ensure that at least a handful of aliases were registered (sanity check)
        int totalMappings = aliasCaptor.getAllValues().size();
        assertTrue("Expected multiple base alias mappings to be registered", totalMappings >= 5);
    }
}
