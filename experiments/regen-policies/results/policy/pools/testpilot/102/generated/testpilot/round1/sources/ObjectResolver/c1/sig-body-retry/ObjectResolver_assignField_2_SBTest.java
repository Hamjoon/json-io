package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_SBTest {

    @Test
    public void testAssignField() {
        // Arrange: create the resolver with the required constructor arguments,
        // a mock JsonObject and a mock Injector.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        JsonObject jsonObj = mock(JsonObject.class);
        Object target = new Object();                     // the object that will receive the injection
        when(jsonObj.getTarget()).thenReturn(target);

        Injector injector = mock(Injector.class);
        // Use a non‑primitive generic type (Integer) so the null value is injected as null.
        when(injector.getGenericType()).thenReturn(Integer.class);
        when(injector.getName()).thenReturn("someField");

        // Act: call assignField with a null RHS.
        resolver.assignField(jsonObj, injector, null);

        // Assert: verify that the injector was asked to inject null into the target.
        verify(injector, times(1)).inject(target, null);
    }
}
