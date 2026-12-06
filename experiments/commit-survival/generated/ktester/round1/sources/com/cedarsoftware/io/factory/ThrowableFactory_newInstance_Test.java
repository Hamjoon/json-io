package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
/* NOTE: The correct Converter class lives in the `com.cedarsoftware.util.convert` package.
   The original import pointed to a non‑existent/incorrect type, causing the mock to be of
   the wrong type. */
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class ThrowableFactory_newInstance_Test {

    /**
     * Class under test.
     */
    private ThrowableFactory factory;

    /**
     * Mocked resolver – all conversions are stubbed.
     */
    @Mock
    private Resolver resolver;

    /**
     * Mocked converter required by {@link Resolver#getConverter()} (used internally by MetaUtils).
     */
    @Mock
    private Converter converter;

    /**
     * Custom throwable that only has a (String) constructor – used to test initCause logic.
     */
    public static class CustomThrowableNoCauseConstructor extends Exception {

        public CustomThrowableNoCauseConstructor(String message) {
            super(message);
        }
    }

    /**
     * Class with only an int constructor – no (String) or (String,Throwable) constructors.
     */
    public static class NoSuitableConstructor extends Exception {

        public NoSuitableConstructor(int i) {
            super("int:" + i);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the factory and the mocks.
        factory = new ThrowableFactory();
        // The resolver needs a non‑null converter for MetaUtils; we simply return the mock.
        // Mark this stubbing as lenient – some tests do not need it.
        lenient().when(resolver.getConverter()).thenReturn(converter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test.
        clearInvocations(resolver, converter);
    }

    private static Stream<Arguments> messageHandlingProvider() {
        return Stream.of(// message present, no cause, no stackTrace
        Arguments.of("java.lang.Exception", new JsonObject() {

            {
                put("detailMessage", "boom");
            }
        }, null, "boom", null), // no message key, no cause, no stackTrace
        Arguments.of("java.lang.Exception", new JsonObject(), null, null, null));
    }

    /**
     * Verify that a Throwable with both a detail message and a cause is created correctly.
     */
    @Test
    void newInstance_withMessageAndCause_returnsThrowableWithMessageAndCause() {
        JsonObject json = new JsonObject();
        json.put("detailMessage", "top level message");
        JsonObject jsonCause = new JsonObject();
        jsonCause.put("@type", "java.lang.IllegalArgumentException");
        jsonCause.put("detailMessage", "inner cause message");
        json.put("cause", jsonCause);
        IllegalArgumentException expectedCause = new IllegalArgumentException("inner cause message");
        when(resolver.toJavaObjects(eq(jsonCause), eq(Throwable.class))).thenReturn(expectedCause);
        Object result = factory.newInstance(IllegalArgumentException.class, json, resolver);
        assertTrue(result instanceof IllegalArgumentException, "Factory should return an instance of the requested class");
        IllegalArgumentException throwable = (IllegalArgumentException) result;
        assertEquals("top level message", throwable.getMessage());
        assertSame(expectedCause, throwable.getCause());
    }

    /**
     * Verify that when only a cause is supplied (no message) the created Throwable
     * has a {@code null} detail message but the cause is set.
     */
    @Test
    void newInstance_withOnlyCause_returnsThrowableWithCauseAndNoMessage() {
        JsonObject json = new JsonObject();
        JsonObject jsonCause = new JsonObject();
        jsonCause.put("@type", "java.lang.RuntimeException");
        json.put("cause", jsonCause);
        RuntimeException expectedCause = new RuntimeException("only cause");
        when(resolver.toJavaObjects(eq(jsonCause), eq(Throwable.class))).thenReturn(expectedCause);
        // The factory still asks the resolver for a “null” cause – we stub it to return null.
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException throwable = (RuntimeException) result;
        assertNull(throwable.getMessage());
        assertSame(expectedCause, throwable.getCause());
    }

    /**
     * Verify that a stack trace supplied in the JSON object is correctly converted
     * and applied to the created Throwable.
     */
    @Test
    void newInstance_withStackTrace_setsStackTraceOnThrowable() {
        JsonObject json = new JsonObject();
        json.put("detailMessage", "msg with stack");
        JsonObject steJson1 = new JsonObject();
        JsonObject steJson2 = new JsonObject();
        Object[] stackArray = new Object[] { steJson1, steJson2 };
        json.put("stackTrace", stackArray);
        StackTraceElement ste1 = new StackTraceElement("ClazzA", "methodA", "ClazzA.java", 10);
        StackTraceElement ste2 = new StackTraceElement("ClazzB", "methodB", "ClazzB.java", 20);
        when(resolver.toJavaObjects(eq(steJson1), eq(StackTraceElement.class))).thenReturn(ste1);
        when(resolver.toJavaObjects(eq(steJson2), eq(StackTraceElement.class))).thenReturn(ste2);
        // The factory still performs a “null” lookup for a cause (none present)
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException throwable = (RuntimeException) result;
        assertArrayEquals(new StackTraceElement[] { ste1, ste2 }, throwable.getStackTrace());
    }

    /**
     * Verify that when neither message nor cause is supplied the factory falls back
     * to the no‑arg constructor of the target class.
     */
    @Test
    void newInstance_withoutMessageOrCause_usesNoArgConstructor() {
        JsonObject json = new JsonObject();
        // The factory will still ask the resolver for a null cause.
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException throwable = (RuntimeException) result;
        assertNull(throwable.getMessage());
        assertNull(throwable.getCause());
    }

    @ParameterizedTest(name = "[{index}] class={0}, message={3}")
    @MethodSource("messageHandlingProvider")
    void newInstance_messageHandling(String className, JsonObject json, Throwable mockCause, String expectedMessage, Throwable expectedCause) {
        Class<?> targetClass;
        try {
            targetClass = Class.forName(className);
        } catch (ClassNotFoundException e) {
            fail("Test setup error: class not found", e);
            return;
        }
        // The factory always asks for a null cause first; we return the mock (or null).
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(mockCause);
        Object result = factory.newInstance(targetClass, json, resolver);
        assertTrue(targetClass.isInstance(result));
        Throwable t = (Throwable) result;
        assertEquals(expectedMessage, t.getMessage(), "Message should match JSON");
        assertSame(expectedCause, t.getCause(), "Cause should be as stubbed (null in this group)");
    }

    @Test
    void newInstance_causeOnly_messageAbsent() {
        JsonObject json = new JsonObject();
        JsonObject causeJson = mock(JsonObject.class);
        json.put("cause", causeJson);
        when(causeJson.getJavaType()).thenReturn((Class) IllegalArgumentException.class);
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        when(resolver.toJavaObjects(eq(causeJson), eq(IllegalArgumentException.class))).thenReturn(cause);
        // The factory still performs a null‑cause lookup.
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        Object result = factory.newInstance(Exception.class, json, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertNull(ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void newInstance_causeAndMessage_bothPresent() {
        JsonObject json = new JsonObject();
        json.put("detailMessage", "boom");
        JsonObject causeJson = mock(JsonObject.class);
        json.put("cause", causeJson);
        when(causeJson.getJavaType()).thenReturn((Class) IllegalArgumentException.class);
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        when(resolver.toJavaObjects(eq(causeJson), eq(IllegalArgumentException.class))).thenReturn(cause);
        // The factory still performs a null‑cause lookup (unused but exercised).
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        Object result = factory.newInstance(Exception.class, json, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals("boom", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void newInstance_customThrowableNoCauseConstructor_initCauseInvoked() {
        JsonObject json = new JsonObject();
        json.put("detailMessage", "msg");
        JsonObject causeJson = mock(JsonObject.class);
        json.put("cause", causeJson);
        when(causeJson.getJavaType()).thenReturn((Class) IllegalStateException.class);
        IllegalStateException cause = new IllegalStateException("state");
        when(resolver.toJavaObjects(eq(causeJson), eq(IllegalStateException.class))).thenReturn(cause);
        // The factory still performs a null‑cause lookup.
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        Object result = factory.newInstance(CustomThrowableNoCauseConstructor.class, json, resolver);
        assertTrue(result instanceof CustomThrowableNoCauseConstructor);
        CustomThrowableNoCauseConstructor ct = (CustomThrowableNoCauseConstructor) result;
        assertEquals("msg", ct.getMessage());
        assertSame(cause, ct.getCause(), "Cause should be attached via initCause()");
    }

    @Test
    void newInstance_causeJsonTypeNull_fallsBackToThrowableClass() {
        JsonObject json = new JsonObject();
        JsonObject causeJson = mock(JsonObject.class);
        json.put("cause", causeJson);
        when(causeJson.getJavaType()).thenReturn(null);
        RuntimeException cause = new RuntimeException("runtime");
        when(resolver.toJavaObjects(eq(causeJson), eq(Throwable.class))).thenReturn(cause);
        // The factory still performs a null‑cause lookup.
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        Object result = factory.newInstance(Exception.class, json, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertNull(ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    void newInstance_nullJsonObject_throwsNPE() {
        assertThrows(NullPointerException.class, () -> factory.newInstance(Exception.class, null, resolver));
    }

    @Test
    void newInstance_nullResolver_throwsNPE() {
        JsonObject json = new JsonObject();
        assertThrows(NullPointerException.class, () -> factory.newInstance(Exception.class, json, null));
    }

    @Test
    void newInstance_nullTargetClass_throwsNPE() {
        JsonObject json = new JsonObject();
        assertThrows(NullPointerException.class, () -> factory.newInstance(null, json, resolver));
    }

    @Test
    void newInstance_noMatchingConstructor_throwsRuntimeException() {
        JsonObject json = new JsonObject();
        json.put("detailMessage", "msg");
        // The factory will still query for a null cause.
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        assertThrows(RuntimeException.class, () -> factory.newInstance(NoSuitableConstructor.class, json, resolver));
    }

    @Test
    void newInstance_stackTraceContainsNonJsonObject_throwsClassCastException() {
        JsonObject json = new JsonObject();
        json.put("stackTrace", new Object[] { "notAJsonObject" });
        // The factory still asks for a null cause.
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        assertThrows(ClassCastException.class, () -> factory.newInstance(Exception.class, json, resolver));
    }

    @Test
    void newInstance_stackTraceResolverThrows_propagatesException() {
        JsonObject json = new JsonObject();
        JsonObject steJson = new JsonObject();
        json.put("stackTrace", new Object[] { steJson });
        when(resolver.toJavaObjects(eq(steJson), eq(StackTraceElement.class))).thenThrow(new IllegalArgumentException("bad stack element"));
        // The factory still asks for a null cause.
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factory.newInstance(Exception.class, json, resolver));
        assertEquals("bad stack element", ex.getMessage());
    }

    @Test
    void newInstance_causeResolverThrows_propagatesRuntimeException() {
        JsonObject json = new JsonObject();
        JsonObject causeJson = mock(JsonObject.class);
        json.put("cause", causeJson);
        when(causeJson.getJavaType()).thenReturn((Class) IllegalArgumentException.class);
        when(resolver.toJavaObjects(eq(causeJson), eq(IllegalArgumentException.class))).thenThrow(new RuntimeException("resolver failure"));
        // The factory still asks for a null cause (won’t be reached, but stubbed for completeness)
        when(resolver.toJavaObjects(isNull(), any())).thenReturn(null);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> factory.newInstance(Exception.class, json, resolver));
        assertEquals("resolver failure", ex.getMessage());
    }
}
