package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_SBTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and register a dummy accessor factory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory dummyFactory = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("dummyFactory", dummyFactory);

        // Use reflection to obtain the internal map that stores factories
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field factoriesField = options.getClass().getDeclaredField("accessorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) factoriesField.get(options);

        // Verify the factory was added
        assertTrue("Factory should be present after addition", factories.containsKey("dummyFactory"));

        // Act – remove the factory
        builder.removeAccessorFactory("dummyFactory");

        // Assert – the factory is no longer present
        assertFalse("Factory should be removed", factories.containsKey("dummyFactory"));
    }
}
