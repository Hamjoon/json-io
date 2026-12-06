package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_SDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a fresh builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory1 = Mockito.mock(InjectorFactory.class);
        InjectorFactory mockFactory2 = Mockito.mock(InjectorFactory.class);

        // Act: add the first factory and capture the returned builder
        ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory1);
        // Add a second factory to verify cumulative behavior
        builder.addInjectorFactory(mockFactory2);

        // Assert: the returned builder is the same instance (fluent API)
        assertSame("addInjectorFactory should return the same builder instance", builder, returnedBuilder);

        // Use reflection to locate the private injectorFactories list, searching the class hierarchy
        Field field = findFieldInHierarchy(ReadOptionsBuilder.class, "injectorFactories");
        assertNotNull("Field 'injectorFactories' should exist in ReadOptionsBuilder hierarchy", field);
        field.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<InjectorFactory> factories = (List<InjectorFactory>) field.get(builder);

        // Verify that both factories are present and in the order they were added
        assertNotNull("Injector factories list should not be null", factories);
        assertEquals("Injector factories list should contain two entries", 2, factories.size());
        assertSame("First factory should be mockFactory1", mockFactory1, factories.get(0));
        assertSame("Second factory should be mockFactory2", mockFactory2, factories.get(1));
    }

    /**
     * Walks up the class hierarchy to find a declared field with the given name.
     *
     * @param startClass the class to start the search from
     * @param fieldName  the name of the field to locate
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findFieldInHierarchy(Class<?> startClass, String fieldName) {
        Class<?> cls = startClass;
        while (cls != null) {
            try {
                return cls.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }
}
