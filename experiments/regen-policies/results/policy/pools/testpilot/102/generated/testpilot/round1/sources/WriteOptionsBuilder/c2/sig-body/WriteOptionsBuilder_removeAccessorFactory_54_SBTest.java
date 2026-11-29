package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SBTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and register two factories
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory dummyFactory = new GetMethodAccessorFactory();
        AccessorFactory keepFactory  = new GetMethodAccessorFactory();

        builder.addAccessorFactory("dummy", dummyFactory);
        builder.addAccessorFactory("keep",  keepFactory);

        // Act – remove the "dummy" factory and attempt to remove a non‑existent one
        builder.removeAccessorFactory("dummy");
        builder.removeAccessorFactory("nonexistent");

        // Use reflection to obtain the internal map of accessor factories
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(options);

        // Assert – "dummy" has been removed, "keep" is still present, and no exception was thrown for the missing key
        assertFalse("Factory 'dummy' should have been removed", factories.containsKey("dummy"));
        assertTrue("Factory 'keep' should still be present", factories.containsKey("keep"));
        assertEquals("Only one factory should remain", 1, factories.size());
    }
}
