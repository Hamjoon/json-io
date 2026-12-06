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
        // Arrange – obtain the initial number of accessor factories that the builder registers by default
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> initialFactories = (Map<String, AccessorFactory>) mapField.get(options);
        int initialSize = initialFactories.size();

        // Register two custom factories
        AccessorFactory dummyFactory = new GetMethodAccessorFactory();
        AccessorFactory keepFactory  = new GetMethodAccessorFactory();

        builder.addAccessorFactory("dummy", dummyFactory);
        builder.addAccessorFactory("keep",  keepFactory);

        // Act – remove the "dummy" factory and attempt to remove a non‑existent one
        builder.removeAccessorFactory("dummy");
        builder.removeAccessorFactory("nonexistent");

        // Retrieve the map again after the modifications
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> factories = (Map<String, AccessorFactory>) mapField.get(options);

        // Assert – "dummy" has been removed, "keep" is still present,
        // and the total number of factories equals the original count plus the one we kept.
        assertFalse("Factory 'dummy' should have been removed", factories.containsKey("dummy"));
        assertTrue("Factory 'keep' should still be present", factories.containsKey("keep"));
        assertEquals("Factory count should be original count plus one (the kept factory)",
                initialSize + 1, factories.size());
    }
}
