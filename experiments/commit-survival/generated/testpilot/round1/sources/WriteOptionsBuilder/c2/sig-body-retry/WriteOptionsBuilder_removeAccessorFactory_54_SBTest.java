package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_54_SBTest {

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // 1. Removing a non‑existent factory should be a no‑op but must return the same builder (fluent API)
        WriteOptionsBuilder sameBuilder = builder.removeAccessorFactory("doesNotExist");
        assertSame("removeAccessorFactory should return the same builder instance", builder, sameBuilder);

        // 2. Add a known accessor factory, verify it is present in the built options
        String factoryName = "myGetMethodFactory";
        builder.addAccessorFactory(factoryName, new GetMethodAccessorFactory());
        WriteOptions optionsWithFactory = builder.build();

        Map<String, ?> factoriesAfterAdd = getAccessorFactoriesMap(optionsWithFactory);
        assertNotNull("Factory map should not be null after addition", factoriesAfterAdd);
        assertNotNull("Factory should be present after addition",
                factoriesAfterAdd.get(factoryName));

        // 3. Remove the factory and verify it is no longer present
        builder.removeAccessorFactory(factoryName);
        WriteOptions optionsAfterRemoval = builder.build();

        Map<String, ?> factoriesAfterRemoval = getAccessorFactoriesMap(optionsAfterRemoval);
        assertNotNull("Factory map should not be null after removal", factoriesAfterRemoval);
        assertNull("Factory should be removed after removeAccessorFactory call",
                factoriesAfterRemoval.get(factoryName));
    }

    /**
     * Uses reflection to obtain the {@code accessorFactories} map from a {@link WriteOptions}
     * instance. This avoids a direct dependency on a public accessor method that may not
     * exist in all library versions.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, ?> getAccessorFactoriesMap(WriteOptions options) throws Exception {
        Field field = WriteOptions.class.getDeclaredField("accessorFactories");
        field.setAccessible(true);
        return (Map<String, ?>) field.get(options);
    }
}
