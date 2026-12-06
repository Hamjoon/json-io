package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_SBTest {

    @Test
    public void testAssignField() {
        // Arrange ------------------------------------------------------------
        // Mock the collaborators required by ObjectResolver's constructor.
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Create the resolver with the mocked dependencies.
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // Mock the JsonObject that holds the target instance.
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.getTarget()).thenReturn(target);

        // Mock the Injector that will receive the injected value.
        Injector injector = mock(Injector.class);
        // The field type for this test is String (non‑primitive, non‑array, non‑JsonObject).
        when(injector.getGenericType()).thenReturn(String.class);
        // The name is not used in this branch but must be stubbed to avoid NPE if accessed.
        when(injector.getName()).thenReturn("dummyField");

        // Act ----------------------------------------------------------------
        resolver.assignField(jsonObj, injector, "hello");

        // Assert -------------------------------------------------------------
        // Verify that the injector was asked to inject the exact value into the target.
        verify(injector, times(1)).inject(target, "hello");
        // No other interactions should have occurred on the injector.
        verifyNoMoreInteractions(injector);
    }

    /** Simple placeholder class used as the target instance for injection. */
    static class DummyTarget {
        // No fields needed; the test only cares that the same instance is passed to the injector.
    }
}
