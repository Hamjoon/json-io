package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_SBTest {

    @Test
    public void testAssignField() {
        // Arrange – create the collaborators required by ObjectResolver
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // ObjectResolver does not have a no‑arg constructor, so we supply the mocks
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // JsonObject that holds the target instance
        JsonObject jsonObj = new JsonObject();
        Object target = new Object();
        jsonObj.setTarget(target);

        // Mock an Injector that pretends to inject an Integer field
        Injector injector = mock(Injector.class);
        // getType() returns a Class, but the generic signature confuses Mockito’s type inference,
        // so we cast explicitly.
        when(injector.getType()).thenReturn((Class<?>) Integer.class);
        when(injector.getGenericType()).thenReturn(null);

        Integer rhs = Integer.valueOf(42);

        // Act – invoke the method under test
        resolver.assignField(jsonObj, injector, rhs);

        // Assert – verify that the injector was used exactly as expected
        verify(injector, times(1)).inject(target, rhs);
        verifyNoMoreInteractions(injector);
    }
}
