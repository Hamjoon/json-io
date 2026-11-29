package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link StackTraceElementFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class StackTraceElementFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a mock JsonObject that supplies the expected fields
        JsonObject json = mock(JsonObject.class);
        when(json.get("className")).thenReturn("com.example.MyClass");
        when(json.get("methodName")).thenReturn("myMethod");
        when(json.get("fileName")).thenReturn("MyClass.java");
        when(json.get("lineNumber")).thenReturn(42);   // JsonObject returns Object, we give an Integer

        // Resolver is not used by the factory, but we provide a mock for completeness
        Resolver resolver = mock(Resolver.class);

        // Act – invoke the factory
        StackTraceElementFactory factory = new StackTraceElementFactory();
        Object result = factory.newInstance(StackTraceElement.class, json, resolver);

        // Assert – the result must be a StackTraceElement with the supplied values
        assertTrue("Result should be a StackTraceElement", result instanceof StackTraceElement);
        StackTraceElement ste = (StackTraceElement) result;

        assertThat(ste.getClassName(), is("com.example.MyClass"));
        assertThat(ste.getMethodName(), is("myMethod"));
        assertThat(ste.getFileName(), is("MyClass.java"));
        assertThat(ste.getLineNumber(), is(42));
    }
}
