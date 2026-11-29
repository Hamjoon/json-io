package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Test for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 * This test verifies the handling of a {@code null} RHS value when the target field
 * is a primitive type. The method should inject the default primitive value
 * (e.g., 0 for {@code int}) using the converter.
 */
public class ObjectResolver_assignField_2_SBDTest {

    // Simple target class with a primitive field.
    public static class Target {
        public int value;
    }

    @Test
    public void testAssignField() {
        // ----- Arrange -------------------------------------------------------
        // Mocks required by ObjectResolver's constructor
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // The converter must return the default primitive value when asked to
        // convert a null to an int.
        Mockito.when(converter.convert(Mockito.isNull(), Mockito.eq(int.class)))
               .thenReturn(0);

        // Real resolver built with the mocked collaborators
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // Target object that will receive the injection
        Target target = new Target();

        // Mock JsonObject that supplies the target instance
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        // Mock Injector that describes the field to be injected
        Injector injector = Mockito.mock(Injector.class);
        Mockito.when(injector.getGenericType()).thenReturn(int.class); // primitive int

        // ----- Act -----------------------------------------------------------
        // RHS value is null – we expect the resolver to ask the converter for the
        // default primitive value and then inject it.
        resolver.assignField(jsonObj, injector, null);

        // ----- Assert --------------------------------------------------------
        // Verify that the injector was asked to inject the default int value (0)
        Mockito.verify(injector, Mockito.times(1))
               .inject(Mockito.eq(target), Mockito.eq(0));
    }
}
