package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_STest {

    // Simple POJO used as the target of field injection
    public static class Dummy {
        public String value;
    }

    @Test
    public void testAssignField() {
        // Arrange: create a JsonObject with a single entry
        JsonObject json = new JsonObject();
        json.put("value", "testString");

        // Create a dummy target instance
        Dummy target = new Dummy();

        // Mock an Injector to verify interaction
        Injector injector = mock(Injector.class);

        // Act: invoke the method under test
        ObjectResolver resolver = new ObjectResolver();
        resolver.assignField(json, injector, target);

        // Assert: verify that the injector was asked to set the correct field/value
        verify(injector, times(1)).set(target, "value", "testString");
        verifyNoMoreInteractions(injector);
    }
}
