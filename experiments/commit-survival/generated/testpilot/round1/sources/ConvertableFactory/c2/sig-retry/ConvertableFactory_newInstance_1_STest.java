package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;
import org.mockito.Mockito;

/**
 * Tests for {@link ConvertableFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class ConvertableFactory_newInstance_1_STest {

    /** Simple POJO used for the test – must have a public no‑arg constructor. */
    public static class SimpleBean {
        // no fields required for this test
    }

    @Test
    public void testNewInstance() {
        // Arrange – create the factory and the required (mocked) arguments
        ConvertableFactory<SimpleBean> factory = new ConvertableFactory<>(SimpleBean.class);
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act – ask the factory to create a new instance of SimpleBean
        Object result = factory.newInstance(SimpleBean.class, mockJson, mockResolver);

        // Assert – the result should be a non‑null instance of SimpleBean
        assertThat(result, notNullValue());
        assertThat(result, instanceOf(SimpleBean.class));
    }
}
