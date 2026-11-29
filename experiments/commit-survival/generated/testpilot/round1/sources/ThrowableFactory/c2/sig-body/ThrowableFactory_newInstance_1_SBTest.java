package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertSame;

public class ThrowableFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange – create the factory and the JSON representation of a Throwable
        ThrowableFactory factory = new ThrowableFactory();

        JsonObject jsonCause = new JsonObject();               // empty object – type will be inferred as Throwable
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "test message");             // DETAIL_MESSAGE key
        jObj.put("cause", jsonCause);                          // CAUSE key

        // Mock a Resolver that will convert the JSON cause into a real Throwable
        Resolver resolver = Mockito.mock(Resolver.class);
        // The factory asks the resolver for a Converter; it is not used for Throwable construction
        Mockito.when(resolver.getConverter()).thenReturn(null);
        // When the resolver is asked to turn the jsonCause into a Throwable, return a known cause
        IllegalArgumentException expectedCause = new IllegalArgumentException("inner cause");
        Mockito.when(resolver.toJavaObjects(Mockito.eq(jsonCause), Mockito.eq(Throwable.class)))
               .thenReturn(expectedCause);

        // Act – invoke the method under test
        Object result = factory.newInstance(RuntimeException.class, jObj, resolver);

        // Assert – the result must be a RuntimeException with the expected message and cause
        assertThat(result, is(RuntimeException.class));
        RuntimeException thrown = (RuntimeException) result;
        assertThat(thrown.getMessage(), is("test message"));
        assertSame(expectedCause, thrown.getCause());

        // Verify that the resolver was used exactly as expected
        Mockito.verify(resolver).toJavaObjects(jsonCause, Throwable.class);
        Mockito.verifyNoMoreInteractions(resolver);
    }
}
