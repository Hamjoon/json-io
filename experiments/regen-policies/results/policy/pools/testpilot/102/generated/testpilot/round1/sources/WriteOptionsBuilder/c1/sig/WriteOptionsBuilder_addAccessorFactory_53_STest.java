package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_53_STest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a fresh builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);

        // Act – add the mock factory under a specific name
        builder.addAccessorFactory("myFactory", mockFactory);

        // Assert – the internal map must contain the entry and the stored value must be the same instance
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AccessorFactory> accessorFactories = (Map<String, AccessorFactory>) mapField.get(builder);

        assertNotNull("Accessor factories map should not be null", accessorFactories);
        assertTrue("Map should contain the added factory name", accessorFactories.containsKey("myFactory"));
        assertSame("Stored factory must be the same instance that was added", mockFactory, accessorFactories.get("myFactory"));

        // Additional checks – adding a second factory with the same name overwrites the previous one
        AccessorFactory secondMock = Mockito.mock(AccessorFactory.class);
        builder.addAccessorFactory("myFactory", secondMock);
        assertEquals("Map size should still be 1 after overwriting", 1, accessorFactories.size());
        assertSame("Factory should be replaced by the second instance", secondMock, accessorFactories.get("myFactory"));

        // Verify that null arguments are rejected (the exact exception type is implementation‑dependent)
        try {
            builder.addAccessorFactory(null, mockFactory);
            fail("Expected an exception when factory name is null");
        } catch (Exception e) {
            // Expected – either NullPointerException or IllegalArgumentException
        }

        try {
            builder.addAccessorFactory("anotherFactory", null);
            fail("Expected an exception when AccessorFactory is null");
        } catch (Exception e) {
            // Expected – either NullPointerException or IllegalArgumentException
        }
    }
}
