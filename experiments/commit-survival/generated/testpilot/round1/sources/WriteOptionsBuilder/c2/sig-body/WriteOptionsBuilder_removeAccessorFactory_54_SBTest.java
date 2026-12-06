package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SBTest {

    @Test
    public void testRemoveAccessorFactory() {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // 1. Removing a non‑existent factory should be a no‑op but must return the same builder (fluent API)
        WriteOptionsBuilder sameBuilder = builder.removeAccessorFactory("doesNotExist");
        assertSame("removeAccessorFactory should return the same builder instance", builder, sameBuilder);

        // 2. Add a known accessor factory, verify it is present in the built options
        String factoryName = "myGetMethodFactory";
        builder.addAccessorFactory(factoryName, new GetMethodAccessorFactory());
        WriteOptions optionsWithFactory = builder.build();
        assertNotNull("Factory should be present after addition",
                optionsWithFactory.getAccessorFactories().get(factoryName));

        // 3. Remove the factory and verify it is no longer present
        builder.removeAccessorFactory(factoryName);
        WriteOptions optionsAfterRemoval = builder.build();
        assertNull("Factory should be removed after removeAccessorFactory call",
                optionsAfterRemoval.getAccessorFactories().get(factoryName));
    }
}
