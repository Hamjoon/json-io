package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Test for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 * <p>
 * The original test failed because {@link ObjectResolver} no longer has a no‑arg
 * constructor and the {@link Injector#set(Object, String, Object)} method
 * signature does not match the call made in the test.  This version creates
 * the required constructor arguments and verifies the actual effect of the
 * method (the target field is populated) rather than trying to verify the
 * internal call to {@code Injector#set}.
 */
public class ObjectResolver_assignField_2_STest {

    /** Simple POJO used as the target of field injection. */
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

        // The ObjectResolver now requires three arguments in its constructor.
        // Use the default implementations for those arguments.
        ReadOptions readOptions = new ReadOptions();          // default options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // default tracker
        Converter converter = new Converter();                // default converter

        // Use a real Injector – it will set the field via reflection.
        Injector injector = new Injector();

        // Act: invoke the method under test
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);
        resolver.assignField(json, injector, target);

        // Assert: the field on the target object has been populated.
        assertEquals("testString", target.value);
    }
}
