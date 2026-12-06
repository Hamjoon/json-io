package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;

import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /**
     * Helper to create a JsonObject with a single key/value pair.
     */
    private JsonObject jsonObject(String key, Object value) {
        JsonObject obj = new JsonObject();
        obj.put(key, value);
        return obj;
    }

    /**
     * 1. Verify that a non‑null detailMessage is transferred to the created Throwable.
     */
    @Test
    public void testNewInstanceWithMessageOnly() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject jObj = jsonObject("detailMessage", "boom!");
        // no cause, no stackTrace
        Resolver resolver = Mockito.mock(Resolver.class);
        // Resolver is not asked for anything in this scenario, so no stubbing needed.

        // Act
        Object result = factory.newInstance(RuntimeException.class, jObj, resolver);

        // Assert
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertEquals("boom!", ex.getMessage());
        assertNull(ex.getCause());
        // default stack trace is left untouched – we only assert that it is not null
        assertNotNull(ex.getStackTrace());
    }

    /**
     * 2. Verify that a null detailMessage is converted to an empty string.
     */
    @Test
    public void testNewInstanceWithNullMessage() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject jObj = jsonObject("detailMessage", null); // explicit null
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(IllegalStateException.class, jObj, resolver);

        // Assert
        assertTrue(result instanceof IllegalStateException);
        IllegalStateException ex = (IllegalStateException) result;
        assertEquals("", ex.getMessage()); // null becomes empty string
        assertNull(ex.getCause());
    }

    /**
     * 3. Verify that a provided cause is attached to the created Throwable.
     *    The resolver is stubbed to return a specific Throwable when converting the cause JsonObject.
     */
    @Test
    public void testNewInstanceWithCause() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();

        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "root cause");
        // The type field is not used by our stub, but we include it for realism.
        causeJson.put("type", RuntimeException.class.getName());

        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "higher level");
        jObj.put("cause", causeJson);

        Resolver resolver = Mockito.mock(Resolver.class);
        // Stub resolver to return a RuntimeException when converting the cause JsonObject.
        RuntimeException expectedCause = new RuntimeException("root cause");
        Mockito.when(resolver.toJavaObjects(Mockito.eq(causeJson), Mockito.eq(RuntimeException.class)))
                .thenReturn(expectedCause);

        // Act
        Object result = factory.newInstance(Exception.class, jObj, resolver);

        // Assert
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        assertEquals("higher level", ex.getMessage());
        assertSame(expectedCause, ex.getCause());
    }

    /**
     * 4. Verify that a provided stackTrace array is converted and set on the created Throwable.
     *    The resolver is stubbed to return a StackTraceElement for each entry.
     */
    @Test
    public void testNewInstanceWithStackTrace() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();

        // Create two dummy JsonObject entries that represent StackTraceElements.
        JsonObject steJson1 = new JsonObject();
        steJson1.put("declaringClass", "com.example.Foo");
        steJson1.put("methodName", "bar");
        steJson1.put("fileName", "Foo.java");
        steJson1.put("lineNumber", 42);

        JsonObject steJson2 = new JsonObject();
        steJson2.put("declaringClass", "com.example.Baz");
        steJson2.put("methodName", "qux");
        steJson2.put("fileName", "Baz.java");
        steJson2.put("lineNumber", 99);

        Object[] stackArray = new Object[]{steJson1, steJson2};

        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "with stack");
        jObj.put("stackTrace", stackArray);

        Resolver resolver = Mockito.mock(Resolver.class);
        // Stub conversion of each JsonObject to a StackTraceElement.
        StackTraceElement ste1 = new StackTraceElement("com.example.Foo", "bar", "Foo.java", 42);
        StackTraceElement ste2 = new StackTraceElement("com.example.Baz", "qux", "Baz.java", 99);
        Mockito.when(resolver.toJavaObjects(steJson1, StackTraceElement.class)).thenReturn(ste1);
        Mockito.when(resolver.toJavaObjects(steJson2, StackTraceElement.class)).thenReturn(ste2);

        // Act
        Object result = factory.newInstance(RuntimeException.class, jObj, resolver);

        // Assert
        assertTrue(result instanceof RuntimeException);
        RuntimeException ex = (RuntimeException) result;
        assertEquals("with stack", ex.getMessage());

        StackTraceElement[] actual = ex.getStackTrace();
        assertEquals(2, actual.length);
        assertEquals(ste1, actual[0]);
        assertEquals(ste2, actual[1]);
    }

    /**
     * 5. Edge case: stackTrace array contains a null element.
     *    The factory should preserve the null entry in the resulting StackTraceElement array.
     */
    @Test
    public void testNewInstanceWithStackTraceContainingNull() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();

        JsonObject steJson = new JsonObject();
        steJson.put("declaringClass", "com.example.Foo");
        steJson.put("methodName", "bar");
        steJson.put("fileName", "Foo.java");
        steJson.put("lineNumber", 10);

        Object[] stackArray = new Object[]{steJson, null};

        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "null element");
        jObj.put("stackTrace", stackArray);

        Resolver resolver = Mockito.mock(Resolver.class);
        StackTraceElement ste = new StackTraceElement("com.example.Foo", "bar", "Foo.java", 10);
        Mockito.when(resolver.toJavaObjects(steJson, StackTraceElement.class)).thenReturn(ste);
        // No stubbing for the null entry – resolver will not be called.

        // Act
        Object result = factory.newInstance(Exception.class, jObj, resolver);

        // Assert
        assertTrue(result instanceof Exception);
        Exception ex = (Exception) result;
        StackTraceElement[] actual = ex.getStackTrace();
        assertEquals(2, actual.length);
        assertEquals(ste, actual[0]);
        assertNull(actual[1]);
    }

    /**
     * 6. Edge case: both cause and stackTrace are null – the factory should still create the Throwable.
     */
    @Test
    public void testNewInstanceWithNoCauseAndNoStackTrace() {
        // Arrange
        ThrowableFactory factory = new ThrowableFactory();
        JsonObject jObj = new JsonObject();
        jObj.put("detailMessage", "plain");

        Resolver resolver = Mockito.mock(Resolver.class);
        // No interactions expected.

        // Act
        Object result = factory.newInstance(NullPointerException.class, jObj, resolver);

        // Assert
        assertTrue(result instanceof NullPointerException);
        NullPointerException ex = (NullPointerException) result;
        assertEquals("plain", ex.getMessage());
        assertNull(ex.getCause());
        assertNotNull(ex.getStackTrace());
    }
}
