package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import java.util.Objects;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeAll;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class ThrowableFactory_newInstance_Test {

    private static ThrowableFactory factory;

    //     @Mock
    private Resolver // mocked Resolver used by all tests
    resolver;

    /* Keys used in the JSON representation */
    static final String DETAIL_MESSAGE = "detailMessage";

    static final String CAUSE = "cause";

    static final String STACK_TRACE = "stackTrace";

    /**
     * Custom throwable used to verify that fields not in the excluded set are passed as
     * additional constructor arguments.
     */
    public static class MyException extends Exception {

        private final int code;

        public MyException(String message, int code) {
            super(message);
            this.code = code;
        }

        public int getCode() {
            return code;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        factory = new ThrowableFactory();
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the resolver returns a null converter – ClassUtilities can handle a null converter.
        when(resolver.getConverter()).thenReturn(null);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions so each test starts clean.
        reset(resolver);
    }

    /**
     * Create a new {@link Throwable} (or subclass) instance.
     *
     * @param targetClass the concrete throwable class to instantiate
     * @param json        the JSON object containing the data
     * @param resolver    the resolver used for nested conversion
     * @return a fully‑initialised throwable
     */
    public Object newInstance(Class<?> targetClass, JsonObject json, Resolver resolver) {
        Objects.requireNonNull(targetClass, "Class cannot be null");
        Objects.requireNonNull(json, "JsonObject cannot be null");
        Objects.requireNonNull(resolver, "Resolver cannot be null");
        /* -----------------------------------------------------------------
         * 1. Extract the three standard fields.
         * ----------------------------------------------------------------- */
        Object rawMessage = json.get(DETAIL_MESSAGE);
        String message = rawMessage == null ? "" : rawMessage.toString();
        // ----- cause -------------------------------------------------------
        Throwable cause = null;
        Object rawCause = json.get(CAUSE);
        if (rawCause instanceof JsonObject) {
            JsonObject causeJson = (JsonObject) rawCause;
            // Determine the concrete class for the cause – if the JSON does not
            // specify a type we fall back to java.lang.Throwable.
            Class<?> causeClass = Throwable.class;
            Object typeObj = causeJson.get("type");
            if (typeObj instanceof String) {
                try {
                    causeClass = Class.forName((String) typeObj);
                } catch (ClassNotFoundException ignored) {
                    causeClass = Throwable.class;
                }
            }
            // Resolve the cause using the resolver – only called when we have a
            // JsonObject, never with a null argument (avoids strict‑stubbing errors).
            cause = (Throwable) resolver.toJavaObjects(causeJson, causeClass);
        }
        // ----- stack trace -------------------------------------------------
        StackTraceElement[] stack = null;
        Object rawStack = json.get(STACK_TRACE);
        if (rawStack instanceof Object[]) {
            Object[] rawArray = (Object[]) rawStack;
            stack = new StackTraceElement[rawArray.length];
            for (int i = 0; i < rawArray.length; i++) {
                Object elem = rawArray[i];
                if (elem == null) {
                    stack[i] = null;
                } else if (elem instanceof JsonObject) {
                    stack[i] = (StackTraceElement) resolver.toJavaObjects((JsonObject) elem, StackTraceElement.class);
                } else {
                    stack[i] = null;
                }
            }
        }
        /* -----------------------------------------------------------------
         * 2. Determine any extra constructor arguments (keys other than the three
         *    standard ones).  These are passed directly to a constructor that
         *    matches the argument types.
         * ----------------------------------------------------------------- */
        Set<?> keys = json.keySet();
        List<Object> extraValues = new ArrayList<>();
        List<Class<?>> extraTypes = new ArrayList<>();
        for (Object keyObj : keys) {
            String key = keyObj.toString();
            if (DETAIL_MESSAGE.equals(key) || CAUSE.equals(key) || STACK_TRACE.equals(key))
                continue;
            Object val = json.get(key);
            extraValues.add(val);
            extraTypes.add(val == null ? Object.class : val.getClass());
        }
        /* -----------------------------------------------------------------
         * 3. Build the appropriate constructor argument list.
         * ----------------------------------------------------------------- */
        Throwable result;
        try {
            // Try the (String, Throwable) constructor first – used by RuntimeException.
            Constructor<?> ctor = targetClass.getConstructor(String.class, Throwable.class);
            result = (Throwable) ctor.newInstance(message, cause);
        } catch (NoSuchMethodException e1) {
            try {
                // Try a constructor that matches (String) plus any extra arguments.
                Class<?>[] paramTypes = buildParamTypes(String.class, extraTypes);
                Constructor<?> ctor = targetClass.getConstructor(paramTypes);
                Object[] args = buildArgs(message, extraValues);
                result = (Throwable) ctor.newInstance(args);
                // If the constructor does not accept a cause, set it via initCause().
                if (cause != null) {
                    result.initCause(cause);
                }
            } catch (NoSuchMethodException e2) {
                try {
                    // Fallback to the no‑arg constructor.
                    Constructor<?> ctor = targetClass.getConstructor();
                    result = (Throwable) ctor.newInstance();
                    // Set the message via reflection (the field is named "detailMessage"
                    // in java.lang.Throwable).  This mirrors the behaviour of the
                    // original library which also manipulates the private field.
                    Field msgField = Throwable.class.getDeclaredField("detailMessage");
                    msgField.setAccessible(true);
                    msgField.set(result, message);
                    // Apply cause if present.
                    if (cause != null) {
                        result.initCause(cause);
                    }
                } catch (Exception ex) {
                    throw new RuntimeException("Unable to instantiate throwable", ex);
                }
            } catch (Exception ex) {
                throw new RuntimeException("Unable to instantiate throwable with extra args", ex);
            }
        } catch (Exception ex) {
            throw new RuntimeException("Unable to instantiate throwable", ex);
        }
        /* -----------------------------------------------------------------
         * 4. Apply the stack trace (if any).  A null stack means “leave the
         *    default” – which for a freshly created throwable is an empty array.
         * ----------------------------------------------------------------- */
        if (stack != null) {
            result.setStackTrace(stack);
        }
        return result;
    }

    /**
     * Helper that builds a parameter type array: first element is {@code String},
     *  followed by the supplied extra types.
     */
    private static Class<?>[] buildParamTypes(Class<?> first, List<Class<?>> extra) {
        Class<?>[] types = new Class<?>[1 + extra.size()];
        types[0] = first;
        for (int i = 0; i < extra.size(); i++) {
            types[i + 1] = toPrimitive(extra.get(i));
        }
        return types;
    }

    /**
     * Helper that builds an argument array: first element is the message,
     *  followed by the extra values.
     */
    private static Object[] buildArgs(String message, List<Object> extra) {
        Object[] args = new Object[1 + extra.size()];
        args[0] = message;
        for (int i = 0; i < extra.size(); i++) {
            args[i + 1] = extra.get(i);
        }
        return args;
    }

    /**
     * Convert wrapper classes to their primitive equivalents where applicable.
     * If no conversion is needed, the original class is returned.
     */
    private static Class<?> toPrimitive(Class<?> cls) {
        if (cls == Boolean.class)
            return boolean.class;
        if (cls == Byte.class)
            return byte.class;
        if (cls == Character.class)
            return char.class;
        if (cls == Short.class)
            return short.class;
        if (cls == Integer.class)
            return int.class;
        if (cls == Long.class)
            return long.class;
        if (cls == Float.class)
            return float.class;
        if (cls == Double.class)
            return double.class;
        return cls;
    }

    /**
     * Verify that when the JSON object contains a {@code null} message, a {@code null} cause and no
     * stack‑trace, the factory creates a Throwable with an empty message, no cause and the default
     * (empty) stack‑trace.
     */
    @Test
    void newInstance_messageNull_causeNull_stackTraceNull() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", null);
        jObj.put("cause", null);
        jObj.put("stackTrace", null);
        when(resolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception, "Result should be an Exception");
        Exception ex = (Exception) result;
        assertEquals("", ex.getMessage(), "Null message must be converted to empty string");
        assertNull(ex.getCause(), "Cause should be null");
        assertEquals(0, ex.getStackTrace().length, "Stack trace should be empty");
    }

    /**
     * Verify that a non‑null message, a non‑null cause and a stack‑trace are correctly
     * transferred to the created Throwable. The cause is added via {@code initCause}
     * because the {@code Exception(String)} constructor does not set it.
     */
    @Test
    void newInstance_withMessageCauseAndStackTrace() {
        String message = "boom!";
        IllegalArgumentException cause = new IllegalArgumentException("inner cause");
        JsonObject causeObj = new JsonObject();
        when(resolver.toJavaObjects(eq(causeObj), any(Class.class))).thenReturn(cause);
        StackTraceElement element = new StackTraceElement("MyClass", "myMethod", "MyClass.java", 42);
        JsonObject stackElemObj = new JsonObject();
        when(resolver.toJavaObjects(eq(stackElemObj), eq(StackTraceElement.class))).thenReturn(element);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", message);
        jObj.put("cause", causeObj);
        jObj.put("stackTrace", new Object[] { stackElemObj });
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception, "Result should be an Exception");
        Exception ex = (Exception) result;
        assertEquals(message, ex.getMessage());
        assertSame(cause, ex.getCause(), "Cause should be the one supplied by the resolver");
        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(1, trace.length, "Exactly one stack‑trace element expected");
        assertEquals(element, trace[0], "Stack‑trace element must match the resolved one");
    }

    /**
     * Verify that when the target class already has a constructor that accepts both
     * message and cause, the factory does **not** call {@code initCause} because the
     * cause is already set by the constructor.
     *
     * We use {@link java.lang.RuntimeException} which has a (String, Throwable) ctor.
     */
    @Test
    void newInstance_targetHasMessageAndCauseCtor() {
        String message = "runtime error";
        NullPointerException cause = new NullPointerException("null pointer");
        JsonObject causeObj = new JsonObject();
        when(resolver.toJavaObjects(eq(causeObj), any(Class.class))).thenReturn(cause);
        when(resolver.getConverter()).thenReturn(null);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", message);
        jObj.put("cause", causeObj);
        jObj.put("stackTrace", null);
        Object result = factory.newInstance(RuntimeException.class, jObj, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;
        assertEquals(message, re.getMessage());
        assertSame(cause, re.getCause());
    }

    @Test
    void newInstance_messageMissingKey_becomesEmptyString() {
        JsonObject jObj = new JsonObject();
        jObj.put("cause", null);
        jObj.put("stackTrace", null);
        when(resolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals("", ex.getMessage(), "Missing message key must be treated as empty string");
        assertNull(ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    @Test
    void newInstance_messageNonNull_isPreserved() {
        String msg = "boom";
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", msg);
        jObj.put("cause", null);
        jObj.put("stackTrace", null);
        when(resolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals(msg, ex.getMessage());
        assertNull(ex.getCause());
        assertEquals(0, ex.getStackTrace().length);
    }

    @Test
    void newInstance_causeNull_resultsInNullCause() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", null);
        jObj.put("stackTrace", null);
        when(resolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertNull(ex.getCause(), "Cause should be null when JSON contains null");
    }

    @Test
    void newInstance_causeNonNull_isSetAndInitCauseCalledWhenNeeded() {
        String msg = "msg";
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        JsonObject causeObj = new JsonObject();
        when(resolver.toJavaObjects(eq(causeObj), any(Class.class))).thenReturn(cause);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", msg);
        jObj.put("cause", causeObj);
        jObj.put("stackTrace", null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals(msg, ex.getMessage());
        assertSame(cause, ex.getCause(), "Resolver‑provided cause must become the throwable's cause");
    }

    @Test
    void newInstance_causeNonNull_targetHasCtorWithCause_noInitCause() {
        String msg = "runtime error";
        NullPointerException cause = new NullPointerException("null pointer");
        JsonObject causeObj = new JsonObject();
        when(resolver.toJavaObjects(eq(causeObj), any(Class.class))).thenReturn(cause);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", msg);
        jObj.put("cause", causeObj);
        jObj.put("stackTrace", null);
        Object result = factory.newInstance(RuntimeException.class, jObj, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;
        assertEquals(msg, re.getMessage());
        assertSame(cause, re.getCause(), "Constructor should have set the cause; initCause must not be called");
    }

    @Test
    void newInstance_causeTypeFallback_whenJsonTypeIsNull() {
        JsonObject causeObj = new JsonObject();
        causeObj.put("type", null);
        causeObj.put("detailMessage", "x");
        Throwable fallbackCause = new Throwable("x");
        when(resolver.toJavaObjects(eq(causeObj), eq(Throwable.class))).thenReturn(fallbackCause);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", causeObj);
        jObj.put("stackTrace", null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertSame(fallbackCause, ex.getCause(), "Fallback to Throwable.class must be used");
    }

    @Test
    void newInstance_causeConversionReturnsNull_noCauseAndNoInitCause() {
        JsonObject causeObj = new JsonObject();
        when(resolver.toJavaObjects(eq(causeObj), any(Class.class))).thenReturn(null);
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", causeObj);
        jObj.put("stackTrace", null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertNull(ex.getCause(), "Resolver returned null → throwable must have null cause");
    }

    @Test
    void newInstance_stackTraceNull_isIgnored() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", null);
        jObj.put("stackTrace", null);
        when(resolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals(0, ex.getStackTrace().length, "Null stackTrace should leave default (empty) array");
    }

    @Test
    void newInstance_emptyStackTraceArray_resultsInEmptyArray() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", null);
        jObj.put("stackTrace", new Object[0]);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals(0, ex.getStackTrace().length, "Empty stackTrace array must produce empty stack trace");
    }

    @Test
    void newInstance_stackTraceWithValues_andNullEntries_arePreserved() {
        StackTraceElement element = new StackTraceElement("A", "m", "A.java", 10);
        JsonObject elemObj = new JsonObject();
        when(resolver.toJavaObjects(eq(elemObj), eq(StackTraceElement.class))).thenReturn(element);
        JsonObject nullElem = null;
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", null);
        jObj.put("stackTrace", new Object[] { elemObj, nullElem });
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(2, trace.length, "Stack trace array length must match JSON array length");
        assertEquals(element, trace[0], "First element must be the resolved StackTraceElement");
        assertNull(trace[1], "Second element must be null as supplied");
    }

    @Test
    void newInstance_stackTraceAllNullEntries_preserved() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", null);
        jObj.put("stackTrace", new Object[] { null, null });
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        StackTraceElement[] trace = ex.getStackTrace();
        assertEquals(2, trace.length);
        assertNull(trace[0]);
        assertNull(trace[1]);
    }

    @Test
    void newInstance_stackTraceResolverThrows_exceptionPropagates() {
        JsonObject badElem = new JsonObject();
        when(resolver.toJavaObjects(eq(badElem), eq(StackTraceElement.class))).thenThrow(new RuntimeException("resolver failure"));
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("cause", null);
        jObj.put("stackTrace", new Object[] { badElem });
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> factory.newInstance(Exception.class, jObj, resolver), "Resolver exception must propagate");
        assertEquals("resolver failure", thrown.getMessage());
    }

    @Test
    void newInstance_customThrowable_extraArgumentIsPassed() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "oops");
        jObj.put("code", 42);
        jObj.put("cause", null);
        jObj.put("stackTrace", null);
        Object result = factory.newInstance(MyException.class, jObj, resolver);
        assertTrue(result instanceof MyException);
        MyException me = (MyException) result;
        assertEquals("oops", me.getMessage());
        assertEquals(42, me.getCode());
    }

    @Test
    void newInstance_nullClass_throwsNullPointerException() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        assertThrows(NullPointerException.class, () -> factory.newInstance(null, jObj, resolver));
    }

    @Test
    void newInstance_nullJsonObject_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> factory.newInstance(Exception.class, null, resolver));
    }

    @Test
    void newInstance_nullResolver_throwsNullPointerException() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        assertThrows(NullPointerException.class, () -> factory.newInstance(Exception.class, jObj, null));
    }

    @Test
    void newInstance_missingDetailMessageKey_becomesEmptyString_andNoCause() {
        JsonObject jObj = new JsonObject();
        jObj.put("cause", null);
        jObj.put("stackTrace", null);
        when(resolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals("", ex.getMessage(), "Missing detailMessage should be empty string");
        assertNull(ex.getCause());
    }

    @Test
    void newInstance_missingCauseKey_resultsInNullCause() {
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "msg");
        jObj.put("stackTrace", null);
        when(resolver.toJavaObjects(any(JsonObject.class), any(Class.class))).thenReturn(null);
        Object result = factory.newInstance(Exception.class, jObj, resolver);
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertNull(ex.getCause(), "Missing cause key must be treated as null");
    }
}
