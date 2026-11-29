package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 */
public class ObjectResolver_assignField_2_SBDTest {

    /** Simple target class used for the test. */
    static class Target {
        public Integer value;
    }

    @Test
    public void testAssignField() {
        // ----- Arrange -------------------------------------------------------
        // Create a target instance that will receive the injected value.
        Target target = new Target();

        // Mock a JsonObject that returns the target when asked.
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        // Mock an Injector that reports the field type as Integer (non‑primitive)
        // and the field name as "value".
        Injector injector = Mockito.mock(Injector.class);
        Mockito.when(injector.getGenericType()).thenReturn(Integer.class);
        Mockito.when(injector.getName()).thenReturn("value");

        // Mock the auxiliary services required by ObjectResolver's constructor.
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Use a real ObjectResolver – the null‑value path does not require any
        // of the resolver's auxiliary services (converter, factories, etc.).
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // ----- Act -----------------------------------------------------------
        // Invoke the method under test with a null RHS value.
        resolver.assignField(jsonObj, injector, null);

        // ----- Assert --------------------------------------------------------
        // Verify that the injector was asked to inject a null value into the target.
        Mockito.verify(injector).inject(target, null);
    }
}
