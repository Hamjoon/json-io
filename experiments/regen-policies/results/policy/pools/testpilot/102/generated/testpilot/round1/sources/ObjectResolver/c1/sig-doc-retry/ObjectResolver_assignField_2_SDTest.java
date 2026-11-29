package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_SDTest {

    @Test
    public void testAssignField() {
        // Arrange – create a JsonObject that contains a single field name.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("myField", null);   // the value stored in the JsonObject is not used by assignField

        // Mock the Injector – we want to verify that setValue is called with the correct arguments.
        Injector injector = mock(Injector.class);

        // The value that should be assigned to the field.
        String rhs = "expectedValue";

        // Mock the collaborators required by ObjectResolver's constructor.
        ReadOptions readOptions = mock(ReadOptions.class);
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Act – invoke the method under test.
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);
        resolver.assignField(jsonObj, injector, rhs);

        // Assert – verify that the injector was asked to set the field correctly.
        verify(injector, times(1)).setValue("myField", rhs);
        verifyNoMoreInteractions(injector);
    }
}
