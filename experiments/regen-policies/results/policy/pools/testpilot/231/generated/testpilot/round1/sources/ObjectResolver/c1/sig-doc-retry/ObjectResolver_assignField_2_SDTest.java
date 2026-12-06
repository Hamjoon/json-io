package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import static org.junit.Assert.*;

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
        // ------------------------------------------------------------
        // Arrange – create the objects required by ObjectResolver.
        // The constructor of ObjectResolver needs three arguments:
        //   ReadOptions, ReferenceTracker and Converter.
        // All three have public no‑arg constructors, so we can use the defaults.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // Build a JsonObject that mimics the internal representation used by
        // ObjectResolver: it must contain the name of the field to set ("$field")
        // and the target object on which the field should be set ("$target").
        JsonObject jsonObj = new JsonObject();
        String fieldName = "myField";
        Dummy target = new Dummy();
        jsonObj.put("$field", fieldName);
        jsonObj.put("$target", target);

        // Use the real Injector – it knows how to set a field via reflection.
        Injector injector = new Injector();

        // The value that should be assigned to the target field.
        String rhs = "hello world";

        // ------------------------------------------------------------
        // Act
        resolver.assignField(jsonObj, injector, rhs);

        // ------------------------------------------------------------
        // Assert – the field on the target object must now contain the value.
        assertEquals("The field should have been set by assignField()", rhs, target.myField);
    }
}
