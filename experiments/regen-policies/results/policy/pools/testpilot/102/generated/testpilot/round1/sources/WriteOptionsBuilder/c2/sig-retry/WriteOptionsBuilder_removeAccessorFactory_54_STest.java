package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_STest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Arrange – create a builder and register two distinct factories
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        GetMethodAccessorFactory getFactory = new GetMethodAccessorFactory();
        IsMethodAccessorFactory isFactory = new IsMethodAccessorFactory();

        // The API requires a name for each factory
        builder.addAccessorFactory("GetMethodAccessorFactory", getFactory);
        builder.addAccessorFactory("IsMethodAccessorFactory", isFactory);

        // Verify both factories are present before removal
        WriteOptions beforeOptions = builder.build();
        List<AccessorFactory> beforeList = getAccessorFactories(beforeOptions);
        assertTrue("GetMethodAccessorFactory should be present before removal", beforeList.contains(getFactory));
        assertTrue("IsMethodAccessorFactory should be present before removal", beforeList.contains(isFactory));

        // Act – remove the GetMethodAccessorFactory by its simple class name
        builder.removeAccessorFactory("GetMethodAccessorFactory");

        // Assert – the GetMethodAccessorFactory is gone, IsMethodAccessorFactory remains
        WriteOptions afterOptions = builder.build();
        List<AccessorFactory> afterList = getAccessorFactories(afterOptions);
        assertFalse("GetMethodAccessorFactory should have been removed", afterList.contains(getFactory));
        assertTrue("IsMethodAccessorFactory should still be present", afterList.contains(isFactory));

        // Act – attempt to remove a non‑existent factory name (should be a no‑op)
        builder.removeAccessorFactory("NonExistingFactory");

        // Assert – the list of factories is unchanged
        WriteOptions finalOptions = builder.build();
        List<AccessorFactory> finalList = getAccessorFactories(finalOptions);
        assertEquals("Factory list should be unchanged after removing a non‑existent name", afterList, finalList);
    }

    /**
     * Uses reflection to obtain the internal list of AccessorFactory instances from a WriteOptions object.
     */
    @SuppressWarnings("unchecked")
    private static List<AccessorFactory> getAccessorFactories(WriteOptions options) throws Exception {
        Field field = WriteOptions.class.getDeclaredField("accessorFactories");
        field.setAccessible(true);
        return (List<AccessorFactory>) field.get(options);
    }
}
