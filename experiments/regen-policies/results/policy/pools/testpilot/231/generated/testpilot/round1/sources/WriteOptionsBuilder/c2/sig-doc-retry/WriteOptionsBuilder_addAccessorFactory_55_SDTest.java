package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addAccessorFactory_55_SDTest {

    @Test
    public void testAddAccessorFactory() throws Exception {
        // Arrange – create a fresh builder and a mock AccessorFactory
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        AccessorFactory mockFactory = Mockito.mock(AccessorFactory.class);
        String factoryName = "myTestFactory";

        // Act – add the mock factory under the chosen name.
        // WriteOptionsBuilder.addAccessorFactory returns a (potentially new) builder instance,
        // so we must capture the returned builder.
        builder = builder.addAccessorFactory(factoryName, mockFactory);

        // Assert – the internal map that holds accessor factories must contain the entry.
        // The field name is not part of the public API, so we locate it via reflection.
        Field[] fields = WriteOptionsBuilder.class.getDeclaredFields();
        boolean found = false;
        for (Field f : fields) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, AccessorFactory> map = (Map<String, AccessorFactory>) f.get(builder);
                if (map != null && map.containsKey(factoryName)) {
                    assertSame("The stored factory must be the same instance that was added",
                               mockFactory, map.get(factoryName));
                    found = true;
                    break;
                }
            }
        }
        assertTrue("WriteOptionsBuilder should store the added AccessorFactory in an internal map", found);
    }
}
