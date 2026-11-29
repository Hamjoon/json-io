package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_SDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock injector factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the mock factory and capture the returned builder
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returned);

        // Use reflection to obtain the private list that stores injector factories.
        List<InjectorFactory> factories = locateInjectorFactoriesList(builder);

        // Verify that the list now contains exactly the mock we added
        assertNotNull("Injector factories list should not be null", factories);
        assertEquals("Injector factories list should contain one element", 1, factories.size());
        assertSame("The stored factory should be the mock we added", mockFactory, factories.get(0));
    }

    /**
     * Retrieves the List<InjectorFactory> from a ReadOptionsBuilder instance.
     * First attempts to access the field named "injectorFactories". If that field
     * does not exist (different library version), it falls back to a heuristic
     * search for a List field that holds InjectorFactory instances.
     */
    @SuppressWarnings("unchecked")
    private static List<InjectorFactory> locateInjectorFactoriesList(ReadOptionsBuilder builder) throws Exception {
        // Preferred: known field name
        try {
            Field field = ReadOptionsBuilder.class.getDeclaredField("injectorFactories");
            field.setAccessible(true);
            return (List<InjectorFactory>) field.get(builder);
        } catch (NoSuchFieldException ignored) {
            // Fallback: search for any List field that appears to hold InjectorFactory objects
            for (Field field : ReadOptionsBuilder.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object value = field.get(builder);
                    if (value instanceof List) {
                        List<?> list = (List<?>) value;
                        // Heuristic: if the list is empty (still acceptable) or its first element is an InjectorFactory,
                        // we treat it as the correct list.
                        if (list.isEmpty() || (list.get(0) instanceof InjectorFactory)) {
                            return (List<InjectorFactory>) list;
                        }
                    }
                }
            }
            throw new IllegalStateException("Unable to locate the injector factories list in ReadOptionsBuilder");
        }
    }
}
