package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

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
        // If the factory also loads the object, it would be via loadObject,
        // but for this test the isObjectFinal flag is enough.

        // Register the mock factory with the Resolver.
        Resolver.addClassFactory(TestBean.class, mockFactory);

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        // ------------------------------------------------------------
        Resolver resolver = new Resolver();
        Object result = resolver.createInstanceUsingClassFactory(TestBean.class, json);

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
