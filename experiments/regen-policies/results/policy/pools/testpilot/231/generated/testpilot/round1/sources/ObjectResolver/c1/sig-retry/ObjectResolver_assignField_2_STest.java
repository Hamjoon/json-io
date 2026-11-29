package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 */
public class ObjectResolver_assignField_2_STest {

    // Simple POJO used as the target of field assignment.
    public static class Sample {
        public String data;
    }

    @Test
    public void testAssignField() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create the object whose field will be set.
        Sample target = new Sample();

        // Build a JsonObject that mimics the structure expected by assignField:
        //   { "name" : "data", "value" : "hello" }
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("name", "data");
        jsonObj.put("value", "hello");

        // Mock an Injector that knows how to locate the field named "data".
        Injector injector = Mockito.mock(Injector.class);
        Field dataField = Sample.class.getField("data"); // public field
        // Injector#getField expects the declaring class and the field name.
        Mockito.when(injector.getField(Sample.class, "data")).thenReturn(dataField);

        // Act ----------------------------------------------------------------
        ObjectResolver resolver = new ObjectResolver();
        resolver.assignField(jsonObj, injector, target);

        // Assert -------------------------------------------------------------
        assertEquals("hello", target.data);
    }
}
