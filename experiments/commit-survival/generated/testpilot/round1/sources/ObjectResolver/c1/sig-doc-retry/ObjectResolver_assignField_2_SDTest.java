package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_SDTest {

    @Test
    public void testAssignField() {
        // Arrange – create a JsonObject that contains the special "$field" entry
        JsonObject json = new JsonObject();
        String expectedFieldName = "myTestField";
        json.put("$field", expectedFieldName);

        // The value that should be assigned to the field
        Object rhs = "someValue";

        // Mock the Injector – we only care that setValue is called with the right argument
        Injector injector = mock(Injector.class);

        // ObjectResolver is not static, so create an instance
        ObjectResolver resolver = new ObjectResolver();

        // Act – invoke the method under test
        resolver.assignField(json, injector, rhs);

        // Assert – verify that the injector was asked to set the correct value
        verify(injector, times(1)).setValue(rhs);

        // Also verify that no other interactions occurred
        verifyNoMoreInteractions(injector);

        // -----------------------------------------------------------------
        // Additional sanity check: when the JsonObject does NOT contain "$field",
        // assignField should *not* call the injector.
        JsonObject jsonWithoutField = new JsonObject(); // empty
        resolver.assignField(jsonWithoutField, injector, rhs);

        // No additional calls should have been made
        verifyNoMoreInteractions(injector);
    }
}
