package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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
        // Arrange
        ObjectResolver resolver = new ObjectResolver();               // real resolver
        Target target = new Target();                                 // object to receive injection

        JsonObject jsonObj = Mockito.mock(JsonObject.class);          // mock JsonObject
        Mockito.when(jsonObj.getTarget()).thenReturn(target);        // jsonObj.getTarget() -> target

        Injector injector = Mockito.mock(Injector.class);            // mock Injector
        Mockito.when(injector.getGenericType()).thenReturn(int.class); // field type is primitive int

        // Act
        resolver.assignField(jsonObj, injector, null);               // RHS is null

        // Assert
        // Expect injector.inject called with target and the default int value (0)
        Mockito.verify(injector, Mockito.times(1))
               .inject(Mockito.eq(target), Mockito.eq(0));
    }
}
