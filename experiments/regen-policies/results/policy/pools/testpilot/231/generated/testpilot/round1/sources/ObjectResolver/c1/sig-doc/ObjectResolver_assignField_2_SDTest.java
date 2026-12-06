package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 */
public class ObjectResolver_assignField_2_SDTest {

    /** Simple POJO used as the target of field injection. */
    public static class Dummy {
        public String myField;
    }

    @Test
    public void testAssignField() throws Exception {
        // Arrange ------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver();

        // Build a JsonObject that mimics the internal representation used by
        // ObjectResolver: it must contain the name of the field to set ("$field")
        // and the target object on which the field should be set ("$target").
        JsonObject jsonObj = new JsonObject();
        String fieldName = "myField";
        Dummy target = new Dummy();
        jsonObj.put("$field", fieldName);
        jsonObj.put("$target", target);

        // Mock the Injector – we only care that its setValue method is invoked
        // with the correct arguments.
        Injector injector = Mockito.mock(Injector.class);

        // The value that should be assigned to the target field.
        String rhs = "hello world";

        // Act ----------------------------------------------------------------
        resolver.assignField(jsonObj, injector, rhs);

        // Assert -------------------------------------------------------------
        // Verify that the injector was asked to set the field on the target
        // with the exact value we supplied.
        Mockito.verify(injector, Mockito.times(1))
               .setValue(target, fieldName, rhs);
    }
}
