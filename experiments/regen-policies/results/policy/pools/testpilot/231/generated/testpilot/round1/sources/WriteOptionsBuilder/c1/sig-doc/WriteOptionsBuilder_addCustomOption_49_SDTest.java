package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addCustomOption_49_SDTest {

    @Test
    public void testAddCustomOption() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a custom option and verify it is stored
        builder.addCustomOption("myKey", "myValue");

        // Use the accessor infrastructure to reach the private 'customOptions' field
        AccessorFactory factory = new AccessorFactory(
                new GetMethodAccessorFactory(),
                new IsMethodAccessorFactory()
        );
        Accessor accessor = factory.createAccessor(WriteOptionsBuilder.class, "customOptions");

        @SuppressWarnings("unchecked")
        Map<String, Object> customMap = (Map<String, Object>) accessor.get(builder);
        assertNotNull("customOptions map should be created after first add", customMap);
        assertEquals("myValue", customMap.get("myKey"));

        // Adding a null value for the same key should remove the entry
        builder.addCustomOption("myKey", null);
        assertFalse("customOptions map should no longer contain the key after removal", customMap.containsKey("myKey"));

        // Verify that the method returns the same builder instance for chaining
        WriteOptionsBuilder returned = builder.addCustomOption("anotherKey", 42);
        assertSame("addCustomOption should return the same builder for chaining", builder, returned);
        assertEquals(42, customMap.get("anotherKey"));
    }
}
