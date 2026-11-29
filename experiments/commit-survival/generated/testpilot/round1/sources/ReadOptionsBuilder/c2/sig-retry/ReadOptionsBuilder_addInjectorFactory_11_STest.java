package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_STest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory to the builder
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert: the builder returns itself (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Use reflection to locate the private List that stores injector factories.
        // The exact field name may change between library versions, so we search
        // for any List field that contains the mock factory we just added.
        List<InjectorFactory> factories = null;
        for (Field field : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                Object value = field.get(builder);
                if (value instanceof List) {
                    List<?> list = (List<?>) value;
                    if (list.contains(mockFactory)) {
                        // Suppress unchecked warning – we know the list holds InjectorFactory instances.
                        @SuppressWarnings("unchecked")
                        List<InjectorFactory> casted = (List<InjectorFactory>) list;
                        factories = casted;
                        break;
                    }
                }
            }
        }

        // Verify that we actually found the list.
        assertNotNull("Could not locate the injector factories list inside ReadOptionsBuilder", factories);

        // Verify that the list now contains exactly the mock factory we added.
        assertEquals("Injector factories list should contain exactly one element", 1, factories.size());
        assertTrue("Injector factories list should contain the added factory", factories.contains(mockFactory));
    }
}
