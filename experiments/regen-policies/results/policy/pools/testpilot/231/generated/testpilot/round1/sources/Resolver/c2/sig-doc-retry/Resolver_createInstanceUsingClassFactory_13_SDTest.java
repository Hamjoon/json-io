package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;   // retained from original test
import com.cedarsoftware.io.ClassFactory;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Resolver_createInstanceUsingClassFactory_13_SDTest {

    // Simple bean used for the test
    public static class TestBean {
        public String value;
    }

    @Test
    public void testCreateInstanceUsingClassFactory() {
        // ------------------------------------------------------------
        // Arrange – create a JsonObject that would normally represent
        // a JSON map for TestBean and register a mock ClassFactory.
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("value", "hello");

        // Mock a ClassFactory that creates a TestBean instance and
        // reports that the object is final (i.e. fully loaded by the factory).
        ClassFactory mockFactory = Mockito.mock(ClassFactory.class);
        TestBean createdBean = new TestBean();
        createdBean.value = "hello";

        Mockito.when(mockFactory.newInstance(TestBean.class)).thenReturn(createdBean);
        Mockito.when(mockFactory.isObjectFinal()).thenReturn(true);

        // Register the mock factory with the Resolver.
        Resolver.addClassFactory(TestBean.class, mockFactory);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        Object result = Resolver.createInstanceUsingClassFactory(TestBean.class, json);

        // ------------------------------------------------------------
        // Assert – verify the returned instance and that the JsonObject
        // was marked as finished because the factory reported a final object.
        // ------------------------------------------------------------
        assertSame("Resolver should return the instance produced by the ClassFactory",
                createdBean, result);

        // JsonObject exposes its finished state via isFinished()
        assertTrue("JsonObject should be marked as finished when the factory reports a final object",
                json.isFinished());

        // Clean‑up – remove the mock factory so it does not affect other tests.
        Resolver.removeClassFactory(TestBean.class);
    }
}
