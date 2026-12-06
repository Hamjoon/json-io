package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_11_SDTest {

    /**
     * Helper that finds the first field in {@code clazz} whose name contains the word
     * "injector" (case‑insensitive) and whose type is assignable from {@link List}.
     *
     * @param clazz the class to inspect
     * @return the matching {@link Field}
     * @throws NoSuchFieldException if no such field exists
     */
    private static Field findInjectorFactoriesField(Class<?> clazz) throws NoSuchFieldException {
        for (Field f : clazz.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())
                && f.getName().toLowerCase().contains("injector")) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("No injector factories List field found in " + clazz);
    }

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange – create a builder and a mock InjectorFactory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act – add the mock factory and capture the returned builder
        ReadOptionsBuilder returned = builder.addInjectorFactory(mockFactory);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addInjectorFactory should return the same builder instance for chaining",
                builder, returned);

        // Assert – the internal injectorFactories list now contains the mock (via reflection)
        Field builderListField = findInjectorFactoriesField(ReadOptionsBuilder.class);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> builderFactories = (List<InjectorFactory>) builderListField.get(builder);
        assertNotNull("Injector factories list in builder should not be null", builderFactories);
        assertTrue("Injector factories list in builder should contain the added factory",
                builderFactories.contains(mockFactory));

        // Additionally verify that the built ReadOptions also carries the factory
        ReadOptions options = builder.build();
        Field optionsListField = findInjectorFactoriesField(ReadOptions.class);
        @SuppressWarnings("unchecked")
        List<InjectorFactory> optionsFactories = (List<InjectorFactory>) optionsListField.get(options);
        assertNotNull("ReadOptions injector factories list should not be null", optionsFactories);
        assertTrue("ReadOptions should contain the added injector factory",
                optionsFactories.contains(mockFactory));
    }
}
