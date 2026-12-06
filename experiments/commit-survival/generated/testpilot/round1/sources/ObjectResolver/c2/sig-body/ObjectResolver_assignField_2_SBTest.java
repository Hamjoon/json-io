package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_SBTest {

    @Test
    public void testAssignField() {
        // Arrange
        ObjectResolver resolver = new ObjectResolver();               // class under test
        JsonObject jsonObj = new JsonObject();                        // holder for the target object
        Object target = new Object();                                 // dummy target instance
        jsonObj.setTarget(target);                                    // associate target with JsonObject

        Injector injector = mock(Injector.class);                     // mock injector
        when(injector.getType()).thenReturn(Integer.class);          // field type is Integer
        when(injector.getGenericType()).thenReturn(null);            // not a generic type

        Integer rhs = Integer.valueOf(42);                            // RHS value to assign

        // Act
        resolver.assignField(jsonObj, injector, rhs);

        // Assert
        // Verify that injector.inject was called exactly once with the target and the RHS value
        verify(injector, times(1)).inject(target, rhs);
        // No other interactions should have occurred on the injector
        verifyNoMoreInteractions(injector);
    }
}
