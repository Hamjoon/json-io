package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

public class Injector_getDisplayName_7_STest {

    @Test
    public void testGetDisplayName() throws Exception {
        // Arrange: create a simple class with a field to obtain a reflective Member
        class Dummy {
            public int myField;
        }

        // Obtain the Field object that will be used as the Member for the Injector
        java.lang.reflect.Field field = Dummy.class.getDeclaredField("myField");

        // Act: construct the Injector with the reflective Field and invoke getDisplayName()
        // Use the constructor that accepts (Field, String, String, boolean)
        // The second argument is the type name as a String.
        Injector injector = new Injector(field,
                                         field.getGenericType().getTypeName(),
                                         "myField",
                                         false);
        String displayName = injector.getDisplayName();

        // Assert: the display name should match the field name supplied to the Injector
        assertEquals("myField", displayName);
    }
}
