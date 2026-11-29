package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapResolver_assignField_5_STest {

    @Test
    public void testAssignField() {
        // Arrange: create a JsonObject with some data
        JsonObject json = new JsonObject();
        json.put("name", "Alice");
        json.put("age", 30);

        // Dummy target object – the actual type is irrelevant for this test
        Object target = new Object();

        // Mock the Injector – we only care that its inject method is called correctly
        Injector injector = mock(Injector.class);

        // Act: invoke the method under test on a MapResolver instance
        MapResolver resolver = new MapResolver();
        resolver.assignField(json, injector, target);

        // Assert: verify that the injector's inject method was called exactly once
        // with the target object and the same JsonObject instance
        verify(injector, times(1)).inject(target, json);
        verifyNoMoreInteractions(injector);
    }
}
