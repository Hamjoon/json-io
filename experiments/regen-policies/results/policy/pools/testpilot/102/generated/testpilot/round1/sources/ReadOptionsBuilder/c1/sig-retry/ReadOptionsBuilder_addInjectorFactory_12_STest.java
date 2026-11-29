package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_STest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a builder and two mock InjectorFactory instances
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory1 = Mockito.mock(InjectorFactory.class);
        InjectorFactory mockFactory2 = Mockito.mock(InjectorFactory.class);

        // Act: add the factories (the API is fluent, so we can chain calls)
        ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory1)
                                                   .addInjectorFactory(mockFactory2);

        // Assert: the returned builder is the same instance (fluent API contract)
        assertSame("addInjectorFactory should return the same builder instance", builder, returnedBuilder);

        // --------------------------------------------------------------------
        // Use reflection to locate the private List<InjectorFactory> field.
        // The exact field name may differ between library versions, so we
        // search for the first List‑typed field that holds the factories.
        // --------------------------------------------------------------------
        Field factoriesField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                factoriesField = f;
                break;
            }
        }
        assertNotNull("Could not locate a List field that stores injector factories", factoriesField);
        factoriesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) factoriesField.get(builder);

        // Verify that the list was created and contains both factories in order
        assertNotNull("Injector factories list should have been created", factories);
        assertEquals("Two factories should have been added", 2, factories.size());
        assertSame("First factory should be mockFactory1", mockFactory1, factories.get(0));
        assertSame("Second factory should be mockFactory2", mockFactory2, factories.get(1));
    }
}
