package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.InjectorFactory;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addInjectorFactory_12_SBDTest {

    @Test
    public void testAddInjectorFactory() throws Exception {
        // Arrange: create a mock InjectorFactory
        InjectorFactory mockFactory = Mockito.mock(InjectorFactory.class);

        // Act: add the factory to a new builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedBuilder = builder.addInjectorFactory(mockFactory);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself for chaining
        assertSame("addInjectorFactory should return the same builder instance", builder, returnedBuilder);

        // -----------------------------------------------------------------
        // Retrieve the injector factories from the built ReadOptions instance.
        // The internal representation may have changed between versions, so we
        // first try to use a public (or package‑private) accessor method. If that
        // method does not exist we fall back to direct field access via reflection.
        // -----------------------------------------------------------------
        List<InjectorFactory> factories;

        try {
            // Preferred: a getter method (e.g., getInjectorFactories())
            Method getter = ReadOptions.class.getDeclaredMethod("getInjectorFactories");
            getter.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<InjectorFactory> result = (List<InjectorFactory>) getter.invoke(options);
            factories = result;
        } catch (NoSuchMethodException e) {
            // Fallback: direct field access. The field name may differ across versions.
            // Try the most likely candidates.
            String[] possibleFieldNames = {"injectorFactories", "injectorFactoryList", "injectorFactory"};
            factories = null;
            for (String fieldName : possibleFieldNames) {
                try {
                    Field field = ReadOptions.class.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    List<InjectorFactory> result = (List<InjectorFactory>) field.get(options);
                    factories = result;
                    break; // success
                } catch (NoSuchFieldException ignored) {
                    // try next candidate
                }
            }
            if (factories == null) {
                fail("Unable to locate injector factories in ReadOptions – tried getter and fields: injectorFactories, injectorFactoryList, injectorFactory");
                return; // unreachable, but keeps compiler happy
            }
        }

        // Verify that the list contains exactly the mock we added
        assertNotNull("injectorFactories list should not be null", factories);
        assertEquals("injectorFactories list should contain exactly one element", 1, factories.size());
        assertSame("The injector factory in the list should be the one we added", mockFactory, factories.get(0));
    }
}
