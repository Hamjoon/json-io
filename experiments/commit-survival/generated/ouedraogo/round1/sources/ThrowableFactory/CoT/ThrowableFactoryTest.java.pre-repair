package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static com.cedarsoftware.util.CollectionUtilities.setOf;

/**
 * Unit tests for {@link ThrowableFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Extraction of public methods.</li>
 *   <li>Basic functionality of {@code newInstance} for the different constructor signatures
 *       (message only, cause only, both, none).</li>
 *   <li>Handling of the optional {@code stackTrace} field.</li>
 *   <li>Verification that {@code isObjectFinal} returns {@code false}.</li>
 *   <li>Edge‑cases such as null values for all optional fields.</li>
 * </ul>
 *
 * A lightweight concrete {@link Resolver} implementation is provided so that the
 * tests can run without any external mocking framework.  The resolver only
 * implements the abstract methods required by the test scenarios.
 */
public class ThrowableFactoryTest
{
    /** Simple concrete Resolver used only for the unit tests. */
    private static class TestResolver extends Resolver
    {
        private final JsonObject causeJson;
        private final Throwable causeInstance;

        TestResolver(JsonObject causeJson, Throwable causeInstance)
        {
            // The super‑constructor arguments are not used by the logic under test,
            // therefore they can safely be {@code null}.
            super(null, null, null);
            this.causeJson = causeJson;
            this.causeInstance = causeInstance;
        }

        /** Returns the predefined {@code causeInstance} when the supplied JsonObject
         *  matches the one that represents the cause; otherwise creates a dummy
         *  {@link StackTraceElement} when the target type is {@code StackTraceElement}.
         */
        @Override
        @SuppressWarnings("unchecked")
        public <T> T toJavaObjects(JsonObject rootObj, Class<T> root)
        {
            if (rootObj == causeJson && Throwable.class.isAssignableFrom(root))
            {
                return (T) causeInstance;
            }
            if (root == StackTraceElement.class)
            {
                // A deterministic StackTraceElement for verification purposes.
                return (T) new StackTraceElement("TestClass", "testMethod", "TestClass.java", 123);
            }
            // For all other conversions the test does not need a value.
            return null;
        }

        // --------------------------------------------------------------------
        // The remaining abstract methods are not required for the behaviour
        // exercised by the test suite and are therefore implemented as no‑ops.
        // --------------------------------------------------------------------
        @Override public void traverseFields(JsonObject jsonObj) {}
        @Override protected Object readWithFactoryIfExists(Object o, Class<?> compType) { return null; }
        @Override protected void traverseCollection(JsonObject jsonObj) {}
        @Override protected void traverseArray(JsonObject jsonObj) {}
        @Override public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {}
    }

    // ------------------------------------------------------------------------
    // Helper methods to build JsonObjects for the different test scenarios.
    // ------------------------------------------------------------------------

    /** Creates a {@link JsonObject} containing only a {@code detailMessage}. */
    private JsonObject jsonWithMessage(String message)
    {
        JsonObject jo = new JsonObject();
        jo.put("detailMessage", message);
        return jo;
    }

    /** Creates a {@link JsonObject} containing only a {@code cause}. */
    private JsonObject jsonWithCause(JsonObject causeJson)
    {
        JsonObject jo = new JsonObject();
        jo.put("cause", causeJson);
        return jo;
    }

    /** Creates a {@link JsonObject} containing both {@code detailMessage} and {@code cause}. */
    private JsonObject jsonWithMessageAndCause(String message, JsonObject causeJson)
    {
        JsonObject jo = new JsonObject();
        jo.put("detailMessage", message);
        jo.put("cause", causeJson);
        return jo;
    }

    /** Creates a {@link JsonObject} that also contains a {@code stackTrace} array. */
    private JsonObject jsonWithStackTrace(Object[] stackTrace)
    {
        JsonObject jo = new JsonObject();
        jo.put("stackTrace", stackTrace);
        return jo;
    }

    /** Merges two JsonObjects into a single one – used to combine message/cause with stackTrace. */
    private JsonObject merge(JsonObject base, JsonObject extra)
    {
        for (Object key : extra.keySet())
        {
            base.put(key, extra.get(key));
        }
        return base;
    }

    // ------------------------------------------------------------------------
    // 1.  Public method signatures (extracted manually for documentation)
    // ------------------------------------------------------------------------
    //
    //   public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
    //   public boolean isObjectFinal()
    //
    // ------------------------------------------------------------------------

    // ------------------------------------------------------------------------
    // 2.  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testIsObjectFinalReturnsFalse()
    {
        ThrowableFactory factory = new ThrowableFactory();
        assertFalse("isObjectFinal should return false", factory.isObjectFinal());
    }

    @Test
    public void testNewInstance_WithMessageOnly()
    {
        String msg = "hello world";
        JsonObject json = jsonWithMessage(msg);
        TestResolver resolver = new TestResolver(null, null);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;
        assertEquals(msg, re.getMessage());
        assertNull("Cause should be null when not supplied", re.getCause());
    }

    @Test
    public void testNewInstance_WithCauseOnly()
    {
        Throwable cause = new IllegalStateException("inner cause");
        JsonObject causeJson = new JsonObject(); // content is irrelevant for this test
        JsonObject json = jsonWithCause(causeJson);
        TestResolver resolver = new TestResolver(causeJson, cause);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;
        assertNull("Message should be null when not supplied", re.getMessage());
        assertSame(cause, re.getCause());
    }

    @Test
    public void testNewInstance_WithMessageAndCause()
    {
        String msg = "combined";
        Throwable cause = new IllegalArgumentException("inner");
        JsonObject causeJson = new JsonObject();
        JsonObject json = jsonWithMessageAndCause(msg, causeJson);
        TestResolver resolver = new TestResolver(causeJson, cause);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;
        assertEquals(msg, re.getMessage());
        assertSame(cause, re.getCause());
    }

    @Test
    public void testNewInstance_WithNoMessageNoCause()
    {
        JsonObject json = new JsonObject(); // empty – no optional fields
        TestResolver resolver = new TestResolver(null, null);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;
        assertNull("Message should be null when not supplied", re.getMessage());
        assertNull("Cause should be null when not supplied", re.getCause());
    }

    // ------------------------------------------------------------------------
    // 3.  Edge‑case tests – stackTrace handling
    // ------------------------------------------------------------------------

    @Test
    public void testNewInstance_WithStackTrace()
    {
        // Prepare a single stack‑trace element as a JsonObject.
        JsonObject elementJson = new JsonObject();
        // The actual fields inside the JsonObject are not interpreted by the
        // factory; the resolver will return a deterministic StackTraceElement.
        Object[] stackArray = new Object[] { elementJson };

        JsonObject json = jsonWithStackTrace(stackArray);
        TestResolver resolver = new TestResolver(null, null);

        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, json, resolver);

        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;
        StackTraceElement[] trace = re.getStackTrace();

        assertNotNull("Stack trace should not be null when provided", trace);
        assertEquals("Exactly one element should be present", 1, trace.length);
        StackTraceElement elem = trace[0];
        assertEquals("TestClass", elem.getClassName());
        assertEquals("testMethod", elem.getMethodName());
        assertEquals("TestClass.java", elem.getFileName());
        assertEquals(123, elem.getLineNumber());
    }

    @Test
    public void testNewInstance_WithMessageCauseAndStackTrace()
    {
        String msg = "full test";
        Throwable cause = new IllegalStateException("root cause");
        JsonObject causeJson = new JsonObject();

        // Stack trace with two elements.
        JsonObject elem1 = new JsonObject();
        JsonObject elem2 = new JsonObject();
        Object[] stackArray = new Object[] { elem1, elem2 };

        JsonObject base = jsonWithMessageAndCause(msg, causeJson);
        JsonObject full = merge(base, jsonWithStackTrace(stackArray));

        TestResolver resolver = new TestResolver(causeJson, cause);
        ThrowableFactory factory = new ThrowableFactory();

        Object result = factory.newInstance(RuntimeException.class, full, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;

        // Verify message and cause.
        assertEquals(msg, re.getMessage());
        assertSame(cause, re.getCause());

        // Verify stack trace.
        StackTraceElement[] trace = re.getStackTrace();
        assertNotNull(trace);
        assertEquals(2, trace.length);
        // Both elements are produced by the resolver – they are identical in this test.
        for (StackTraceElement e : trace)
        {
            assertEquals("TestClass", e.getClassName());
            assertEquals("testMethod", e.getMethodName());
            assertEquals("TestClass.java", e.getFileName());
            assertEquals(123, e.getLineNumber());
        }
    }

    // ------------------------------------------------------------------------
    // 4.  Additional edge case – null stackTrace entry handling
    // ------------------------------------------------------------------------

    @Test
    public void testNewInstance_WithNullStackTraceEntry()
    {
        // An array containing a null entry should result in a null element
        // in the final StackTraceElement[] (the factory copies the null).
        Object[] stackArray = new Object[] { null };

        JsonObject json = jsonWithStackTrace(stackArray);
        TestResolver resolver = new TestResolver(null, null);
        ThrowableFactory factory = new ThrowableFactory();

        Object result = factory.newInstance(RuntimeException.class, json, resolver);
        assertTrue(result instanceof RuntimeException);
        RuntimeException re = (RuntimeException) result;

        StackTraceElement[] trace = re.getStackTrace();
        assertNotNull(trace);
        assertEquals(1, trace.length);
        assertNull("Null entry in JSON array should become null StackTraceElement", trace[0]);
    }
}
