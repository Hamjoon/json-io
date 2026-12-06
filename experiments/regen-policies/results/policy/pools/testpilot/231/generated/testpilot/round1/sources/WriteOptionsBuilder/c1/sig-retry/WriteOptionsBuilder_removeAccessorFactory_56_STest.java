package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeAccessorFactory_56_STest {

    // Simple dummy factory used for the test
    private static class DummyFactory implements AccessorFactory {
        @Override
        public Accessor buildAccessor(Field field,
                                      Map<Class<?>, Map<String, String>> classToFieldMap,
                                      String name) {
            // Not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testRemoveAccessorFactory() throws Exception {
        // Create a builder and add two factories: one dummy and one real
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        DummyFactory dummy = new DummyFactory();
        GetMethodAccessorFactory real = new GetMethodAccessorFactory();

        // add factories (the API expects a name and the factory)
        builder.addAccessorFactory("dummyFactory", dummy);
        builder.addAccessorFactory("realFactory", real);

        // Verify both factories are present via reflection
        Field f = WriteOptionsBuilder.class.getDeclaredField("accessorFactories");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<AccessorFactory> factories = (List<AccessorFactory>) f.get(builder);
        assertTrue("Both factories should be present before removal",
                factories.stream().anyMatch(p -> p instanceof DummyFactory) &&
                factories.stream().anyMatch(p -> p instanceof GetMethodAccessorFactory));

        // Remove the dummy factory and verify the fluent return value
        WriteOptionsBuilder returned = builder.removeAccessorFactory("dummyFactory");
        assertSame("removeAccessorFactory should return the same builder instance", builder, returned);

        // Verify dummy factory is gone but the real one remains
        factories = (List<AccessorFactory>) f.get(builder);
        assertFalse("Dummy factory should have been removed",
                factories.stream().anyMatch(p -> p instanceof DummyFactory));
        assertTrue("Real GetMethodAccessorFactory should still be present",
                factories.stream().anyMatch(p -> p instanceof GetMethodAccessorFactory));

        // Attempt to remove a non‑existent factory name – should leave the list unchanged
        int sizeBefore = factories.size();
        builder.removeAccessorFactory("nonExistentFactory");
        factories = (List<AccessorFactory>) f.get(builder);
        assertEquals("Removing a non‑existent factory should not change the list size",
                sizeBefore, factories.size());
    }
}
