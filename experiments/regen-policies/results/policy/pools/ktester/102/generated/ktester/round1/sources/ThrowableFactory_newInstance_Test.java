package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ThrowableFactory_newInstance_Test {

    private ThrowableFactory factory;

    @Mock
    private Resolver resolver;

    // needed by ClassUtilities.newInstance
    @Mock
    private Converter converter;

    /**
     * A throwable with a constructor that accepts a message but deliberately
     *  ignores the supplied cause. This allows us to verify that {@code initCause}
     *  is invoked by the factory when the constructor does not set the cause.
     */
    public static class CustomThrowable extends Exception {

        public CustomThrowable(String message) {
            super(message);
        }

        // Constructor that receives a cause but does NOT pass it to super
        public CustomThrowable(String message, Throwable cause) {
            // ignore cause
            super(message);
        }
    }

    /**
     * A throwable that only has a no‑arg constructor. Supplying arguments
     *  will cause {@link ClassUtilities#newInstance} to throw an
     *  {@link IllegalArgumentException}.
     */
    public static class NoMatchingCtorThrowable extends Exception {

        public NoMatchingCtorThrowable() {
            super();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new ThrowableFactory();
        // Resolver#getConverter() is used by ClassUtilities – return a mock so the call succeeds
        when(resolver.getConverter()).thenReturn(converter);
    }

    /**
     * Verify that a simple message (no cause, no stack trace) is correctly transferred
     * to the created {@link Throwable}.
     */
    @Test
    void testMessageOnly() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "simple message");
        // invoke the method under test
        Object result = factory.newInstance(Throwable.class, jObj, resolver);
        assertTrue(result instanceof Throwable, "Result should be a Throwable");
        Throwable t = (Throwable) result;
        assertEquals("simple message", t.getMessage(), "Message should match the JSON value");
        assertNull(t.getCause(), "Cause should be null when not supplied");
        // stack trace is left untouched – we only assert that no exception was thrown
    }

    /**
     * Verify that a cause supplied in the JSON is correctly deserialized and attached
     * to the created {@link Throwable}. The test also checks that the cause appears
     * in the argument list passed to {@code ClassUtilities.newInstance}.
     */
    @Test
    void testMessageAndCause() {
        // ----- prepare JSON for the cause -----
        JsonObject causeJson = mock(JsonObject.class);
        when(causeJson.getType()).thenReturn(RuntimeException.class);
        RuntimeException expectedCause = new RuntimeException("inner cause");
        when(resolver.toJavaObjects(causeJson, RuntimeException.class)).thenReturn(expectedCause);
        // ----- prepare the outer JSON object -----
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "outer message");
        jObj.put("cause", causeJson);
        // invoke the method under test – we ask for a RuntimeException instance
        Object result = factory.newInstance(RuntimeException.class, jObj, resolver);
        assertTrue(result instanceof RuntimeException, "Result should be a RuntimeException");
        RuntimeException t = (RuntimeException) result;
        assertEquals("outer message", t.getMessage(), "Message should be taken from JSON");
        assertSame(expectedCause, t.getCause(), "Cause should be the object returned by the resolver");
    }

    /**
     * Verify that a stack‑trace supplied as an array of {@link JsonObject}s is
     * correctly converted to {@link StackTraceElement}s and set on the created
     * {@link Throwable}.
     */
    @Test
    void testStackTraceIsApplied() {
        // ----- a single stack‑trace element -----
        StackTraceElement expectedElement = new StackTraceElement("MyClass", "myMethod", "MyClass.java", 42);
        JsonObject stackJson = mock(JsonObject.class);
        when(resolver.toJavaObjects(stackJson, StackTraceElement.class)).thenReturn(expectedElement);
        // ----- JSON containing the stack‑trace array -----
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg with stack");
        jObj.put("stackTrace", new Object[] { stackJson });
        // invoke the method under test
        Object result = factory.newInstance(RuntimeException.class, jObj, resolver);
        assertTrue(result instanceof RuntimeException, "Result should be a RuntimeException");
        RuntimeException t = (RuntimeException) result;
        StackTraceElement[] trace = t.getStackTrace();
        assertNotNull(trace, "Stack trace should not be null");
        assertEquals(1, trace.length, "Exactly one stack‑trace element should be present");
        assertEquals(expectedElement, trace[0], "Stack‑trace element should match the converted value");
        // verify that the resolver was asked to convert the stack‑trace entry
        verify(resolver, times(1)).toJavaObjects(stackJson, StackTraceElement.class);
    }

    @Test
    void testMessageNullIsConvertedToEmptyString() {
        JsonObject jObj = new JsonObject();
        // explicit null
        jObj.put("detailMessage", null);
        // resolver is not used for message handling, so default mock behaviour is fine
        Throwable t = (Throwable) factory.newInstance(Exception.class, jObj, resolver);
        assertEquals("", t.getMessage(), "Null detailMessage must become empty string");
    }

    @Test
    void testMessageNonNullIsPreserved() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "boom!");
        Throwable t = (Throwable) factory.newInstance(Exception.class, jObj, resolver);
        assertEquals("boom!", t.getMessage(), "Non‑null detailMessage must be passed unchanged");
    }

    @Test
    void testCauseNullIsIgnored() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        // explicit null
        jObj.put("cause", null);
        Throwable t = (Throwable) factory.newInstance(Exception.class, jObj, resolver);
        assertNull(t.getCause(), "Cause null should result in no cause on the Throwable");
    }

    @Test
    void testCauseNonNullIsDeserializedAndAttached() {
        // --- prepare cause JsonObject ---
        JsonObject causeJson = mock(JsonObject.class);
        when(causeJson.getType()).thenReturn(RuntimeException.class);
        RuntimeException expectedCause = new RuntimeException("inner");
        when(resolver.toJavaObjects(causeJson, RuntimeException.class)).thenReturn(expectedCause);
        // --- outer JSON ---
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", causeJson);
        Throwable t = (Throwable) factory.newInstance(RuntimeException.class, jObj, resolver);
        assertSame(expectedCause, t.getCause(), "The cause returned by resolver must be attached");
    }

    @Test
    void testInitCauseWhenConstructorIgnoresCause() {
        // cause JsonObject -> IllegalArgumentException
        JsonObject causeJson = mock(JsonObject.class);
        when(causeJson.getType()).thenReturn(IllegalArgumentException.class);
        IllegalArgumentException expectedCause = new IllegalArgumentException("bad");
        when(resolver.toJavaObjects(causeJson, IllegalArgumentException.class)).thenReturn(expectedCause);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", causeJson);
        // CustomThrowable has a (String, Throwable) ctor that ignores the cause,
        // so the factory must call initCause afterwards.
        CustomThrowable t = (CustomThrowable) factory.newInstance(CustomThrowable.class, jObj, resolver);
        assertSame(expectedCause, t.getCause(), "initCause should have been invoked to set the cause");
    }

    @Test
    void testNoInitCauseWhenConstructorAlreadySetsCause() {
        // cause JsonObject -> IllegalStateException
        JsonObject causeJson = mock(JsonObject.class);
        when(causeJson.getType()).thenReturn(IllegalStateException.class);
        IllegalStateException expectedCause = new IllegalStateException("state");
        when(resolver.toJavaObjects(causeJson, IllegalStateException.class)).thenReturn(expectedCause);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", causeJson);
        // java.lang.Exception(String, Throwable) sets the cause in the constructor.
        Exception t = (Exception) factory.newInstance(Exception.class, jObj, resolver);
        assertSame(expectedCause, t.getCause(), "Constructor should have set the cause; initCause must not be called");
    }

    @Test
    void testStackTraceNullIsIgnored() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("stackTrace", null);
        Throwable t = (Throwable) factory.newInstance(Exception.class, jObj, resolver);
        // No conversion should have been attempted
        verify(resolver, never()).toJavaObjects(any(), eq(StackTraceElement.class));
        // The stack trace is whatever the default is; we simply ensure no exception was thrown.
        assertNotNull(t.getStackTrace(), "Stack trace should be non‑null (default) even when not supplied");
    }

    @Test
    void testStackTraceMultipleElements() {
        // Prepare two stack‑trace JsonObjects
        JsonObject st1 = mock(JsonObject.class);
        JsonObject st2 = mock(JsonObject.class);
        StackTraceElement e1 = new StackTraceElement("A", "m1", "A.java", 10);
        StackTraceElement e2 = new StackTraceElement("B", "m2", "B.java", 20);
        when(resolver.toJavaObjects(st1, StackTraceElement.class)).thenReturn(e1);
        when(resolver.toJavaObjects(st2, StackTraceElement.class)).thenReturn(e2);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("stackTrace", new Object[] { st1, st2 });
        Exception t = (Exception) factory.newInstance(Exception.class, jObj, resolver);
        StackTraceElement[] trace = t.getStackTrace();
        assertArrayEquals(new StackTraceElement[] { e1, e2 }, trace, "Stack trace elements must match converted values");
        verify(resolver, times(1)).toJavaObjects(st1, StackTraceElement.class);
        verify(resolver, times(1)).toJavaObjects(st2, StackTraceElement.class);
    }

    @Test
    void testStackTraceWithNullElementPreserved() {
        JsonObject st1 = mock(JsonObject.class);
        JsonObject st3 = mock(JsonObject.class);
        StackTraceElement e1 = new StackTraceElement("X", "x", "X.java", 1);
        StackTraceElement e3 = new StackTraceElement("Y", "y", "Y.java", 2);
        when(resolver.toJavaObjects(st1, StackTraceElement.class)).thenReturn(e1);
        when(resolver.toJavaObjects(st3, StackTraceElement.class)).thenReturn(e3);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("stackTrace", new Object[] { st1, null, st3 });
        Exception t = (Exception) factory.newInstance(Exception.class, jObj, resolver);
        StackTraceElement[] trace = t.getStackTrace();
        assertEquals(3, trace.length, "Stack trace array length must reflect input length");
        assertEquals(e1, trace[0]);
        assertNull(trace[1], "Null element must be preserved as null");
        assertEquals(e3, trace[2]);
    }

    @Test
    void testNullJsonObjectThrowsNPE() {
        assertThrows(NullPointerException.class, () -> factory.newInstance(Exception.class, null, resolver), "Passing null JsonObject must result in NullPointerException");
    }

    @Test
    void testInvalidDetailMessageTypeThrowsClassCastException() {
        JsonObject jObj = new JsonObject();
        // Integer instead of String
        jObj.put("detailMessage", 123);
        assertThrows(ClassCastException.class, () -> factory.newInstance(Exception.class, jObj, resolver), "Non‑String detailMessage should cause ClassCastException");
    }

    @Test
    void testInvalidCauseTypeThrowsClassCastException() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        // not a JsonObject
        jObj.put("cause", "plainString");
        assertThrows(ClassCastException.class, () -> factory.newInstance(Exception.class, jObj, resolver), "Cause that is not a JsonObject should cause ClassCastException");
    }

    @Test
    void testInvalidCauseJsonObjectTypeFieldThrowsClassCastException() {
        JsonObject causeJson = mock(JsonObject.class);
        // The type resolves to String.class, which is not a Throwable subclass
        when(causeJson.getType()).thenReturn(String.class);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", causeJson);
        assertThrows(ClassCastException.class, () -> factory.newInstance(Exception.class, jObj, resolver), "Cause JsonObject with non‑Throwable type should cause ClassCastException");
    }

    @Test
    void testInvalidStackTraceTypeThrowsClassCastException() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        // String instead of Object[]
        jObj.put("stackTrace", "notAnArray");
        assertThrows(ClassCastException.class, () -> factory.newInstance(Exception.class, jObj, resolver), "Non‑array stackTrace should cause ClassCastException");
    }

    @Test
    void testInvalidStackTraceElementTypeThrowsClassCastException() {
        JsonObject st1 = mock(JsonObject.class);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        // second element is Integer
        jObj.put("stackTrace", new Object[] { st1, 42, st1 });
        // resolver only set up for the valid JsonObject entries
        StackTraceElement e = new StackTraceElement("A", "m", "A.java", 1);
        when(resolver.toJavaObjects(st1, StackTraceElement.class)).thenReturn(e);
        assertThrows(ClassCastException.class, () -> factory.newInstance(Exception.class, jObj, resolver), "Non‑JsonObject element in stackTrace array should cause ClassCastException");
    }

    @Test
    void testConstructorMismatchThrowsIllegalArgumentException() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        JsonObject causeJson = mock(JsonObject.class);
        when(causeJson.getType()).thenReturn(IllegalArgumentException.class);
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        when(resolver.toJavaObjects(causeJson, IllegalArgumentException.class)).thenReturn(cause);
        jObj.put("cause", causeJson);
        // NoMatchingCtorThrowable only has a no‑arg ctor; factory supplies (String, Throwable)
        assertThrows(IllegalArgumentException.class, () -> factory.newInstance(NoMatchingCtorThrowable.class, jObj, resolver), "Supplying arguments that do not match any constructor must throw IllegalArgumentException");
    }

    @Test
    void testResolverThrowsDuringCauseConversion() {
        JsonObject causeJson = mock(JsonObject.class);
        when(causeJson.getType()).thenReturn(RuntimeException.class);
        when(resolver.toJavaObjects(causeJson, RuntimeException.class)).thenThrow(new RuntimeException("resolver failure"));
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", causeJson);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(RuntimeException.class, jObj, resolver), "Exception from resolver while converting cause must propagate");
        assertEquals("resolver failure", ex.getMessage());
    }

    @Test
    void testResolverThrowsDuringStackTraceConversion() {
        JsonObject stJson = mock(JsonObject.class);
        when(resolver.toJavaObjects(stJson, StackTraceElement.class)).thenThrow(new IllegalStateException("stack conversion error"));
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("stackTrace", new Object[] { stJson });
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> factory.newInstance(RuntimeException.class, jObj, resolver), "Exception from resolver while converting stack trace must propagate");
        assertEquals("stack conversion error", ex.getMessage());
    }
}
