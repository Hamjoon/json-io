package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.ClassFactory;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Resolver_createInstanceUsingClassFactory_13_SDTest {

    // Simple POJO used for the test
    public static class TestClass {
        public int value;
    }

    @Test
    public void testCreateInstanceUsingClassFactory() {
        // ------------------------------------------------------------
        // 1. Prepare a mock ClassFactory that will be associated with TestClass
        // ------------------------------------------------------------
        ClassFactory mockFactory = Mockito.mock(ClassFactory.class);
        TestClass created = new TestClass();
        created.value = 42;                     // value that the factory “loads”

        // The factory creates the instance …
        Mockito.when(mockFactory.newInstance(TestClass.class)).thenReturn(created);
        // … and reports that the object is final (i.e. fully loaded)
        Mockito.when(mockFactory.isObjectFinal()).thenReturn(true);
        // The factory may also be asked to load values; we simply verify the call
        Mockito.doNothing().when(mockFactory).setValues(created, Mockito.any(JsonObject.class));

        // Register the factory with the Resolver (static registration)
        Resolver.addClassFactory(TestClass.class, mockFactory);

        // ------------------------------------------------------------
        // 2. Build a JsonObject that would normally represent a TestClass instance
        // ------------------------------------------------------------
        // JsonReader parses a JSON string into a JsonObject; the special "_type"
        // property tells the resolver which class to instantiate.
        String json = "{\"_type\":\"com.cedarsoftware.io.Resolver_createInstanceUsingClassFactory_13_SDTest$TestClass\",\"value\":99}";
        JsonReader reader = new JsonReader();
        JsonObject jsonObj = reader.readJsonObject(json);

        // ------------------------------------------------------------
        // 3. Invoke the method under test
        // ------------------------------------------------------------
        Resolver resolver = new Resolver();
        Object result = resolver.createInstanceUsingClassFactory(TestClass.class, jsonObj);

        // ------------------------------------------------------------
        // 4. Verify the outcome
        // ------------------------------------------------------------
        // a) The returned object must be the one produced by the factory
        assertSame(created, result);
        // b) The factory must have been asked to create the instance
        Mockito.verify(mockFactory, Mockito.times(1)).newInstance(TestClass.class);
        // c) Because the factory reports the object as final, the JsonObject must be marked finished
        assertTrue("JsonObject should be marked finished after a final factory", jsonObj.isFinished());
        // d) The factory’s setValues method should have been called (even though it does nothing)
        Mockito.verify(mockFactory, Mockito.times(1)).setValues(created, jsonObj);
    }
}
