package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@link ConvertableFactory#newInstance(Class, JsonObject, Resolver)} method.
 * The test verifies that when a target class defines a constructor
 * {@code (JsonObject, Resolver)} the factory creates an instance using that constructor
 * and passes the supplied arguments unchanged.
 */
public class ConvertableFactory_newInstance_1_STest {

    /** Simple bean used only for this test. */
    public static class TestBean {
        public final JsonObject jsonObject;
        public final Resolver resolver;

        public TestBean(JsonObject jsonObject, Resolver resolver) {
            this.jsonObject = jsonObject;
            this.resolver = resolver;
        }
    }

    @Test
    public void testNewInstance() {
        // Arrange – create mocks for the parameters that will be passed to the constructor
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver   mockRes  = Mockito.mock(Resolver.class);

        // Act – ask the factory to create a new instance of TestBean
        ConvertableFactory<TestBean> factory = new ConvertableFactory<>(TestBean.class);
        Object result = factory.newInstance(TestBean.class, mockJson, mockRes);

        // Assert – the returned object must be a TestBean and must contain the same mocks
        assertNotNull("Factory returned null", result);
        assertTrue("Factory did not create a TestBean", result instanceof TestBean);

        TestBean bean = (TestBean) result;
        assertSame("JsonObject not passed correctly to constructor", mockJson, bean.jsonObject);
        assertSame("Resolver not passed correctly to constructor", mockRes, bean.resolver);
    }
}
