package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class ThrowableFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // ----- Arrange -------------------------------------------------------
        // Main JsonObject that represents the Throwable to be created
        JsonObject main = new JsonObject();
        // The key names used by ThrowableFactory are defined as private constants.
        // Use the literal values that the factory expects.
        main.put("detailMessage", "top‑level message");

        // ----- Cause ---------------------------------------------------------
        // Mock a JsonObject that will act as the serialized cause
        JsonObject causeJson = Mockito.mock(JsonObject.class);
        // The factory asks the JsonObject for its type; we return IllegalArgumentException
        Mockito.when(causeJson.getType()).thenReturn(IllegalArgumentException.class);
        // The resolver will turn the causeJson into a real Throwable
        IllegalArgumentException causeThrowable = new IllegalArgumentException("inner cause");

        // ----- Stack trace ----------------------------------------------------
        JsonObject stackJson1 = Mockito.mock(JsonObject.class);
        JsonObject stackJson2 = Mockito.mock(JsonObject.class);
        Object[] stackArray = new Object[]{stackJson1, stackJson2};

        // ----- Resolver -------------------------------------------------------
        Resolver resolver = Mockito.mock(Resolver.class);
        // getConverter() is required by ClassUtilities – provide a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(resolver.getConverter()).thenReturn(mockConverter);

        // Resolve the cause
        Mockito.when(resolver.toJavaObjects(causeJson, IllegalArgumentException.class))
               .thenReturn(causeThrowable);
        // Resolve the two stack‑trace elements
        StackTraceElement ste1 = new StackTraceElement("MyClass", "myMethod", "MyClass.java", 10);
        StackTraceElement ste2 = new StackTraceElement("OtherClass", "otherMethod", "OtherClass.java", 20);
        Mockito.when(resolver.toJavaObjects(stackJson1, StackTraceElement.class)).thenReturn(ste1);
        Mockito.when(resolver.toJavaObjects(stackJson2, StackTraceElement.class)).thenReturn(ste2);

        // Populate the main JsonObject with cause and stack‑trace
        main.put("cause", causeJson);
        main.put("stackTrace", stackArray);

        // ----- Act -----------------------------------------------------------
        ThrowableFactory factory = new ThrowableFactory();
        Exception result = (Exception) factory.newInstance(Exception.class, main, resolver);

        // ----- Assert ---------------------------------------------------------
        // Message must be the one we supplied
        assertEquals("top‑level message", result.getMessage());

        // Cause must be the one produced by the resolver and must have been
        // attached via initCause (because the Exception constructor we used
        // does not set the cause when only a message is supplied)
        assertSame(causeThrowable, result.getCause());

        // Stack trace must contain the two elements we mocked
        StackTraceElement[] trace = result.getStackTrace();
        assertThat(trace, arrayWithSize(2));
        assertThat(trace[0], is(ste1));
        assertThat(trace[1], is(ste2));
    }
}
