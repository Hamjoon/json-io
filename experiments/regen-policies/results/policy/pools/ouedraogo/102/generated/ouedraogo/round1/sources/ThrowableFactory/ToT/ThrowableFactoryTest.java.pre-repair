package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import static org.junit.Assert.*;

public class ThrowableFactoryTest {

    /** -----------------------------------------------------------------------
     *  A very small concrete Resolver used only for the tests in this file.
     *  It implements the abstract methods with no‑ops and provides a
     *  simple implementation of {@code toJavaObjects} that can convert the
     *  JSON representations used in the tests into {@link Throwable} and
     *  {@link StackTraceElement} instances.
     *  --------------------------------------------------------------------- */
    private static class StubResolver extends Resolver {
        StubResolver() {
            super(null, null, null);
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // No‑op – not needed for the tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Type compType) {
            return null;
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        protected Object resolveArray(Type suggestedType, List<Object> list) {
            return null;
        }

        /** Simple conversion logic used by the tests.
         *
         *  @param rootObj the JSON object to convert
         *  @param rootType the target Java type
         *  @return a newly created instance of {@code rootType}
         */
        @Override
        @SuppressWarnings("unchecked")
        public <T> T toJavaObjects(JsonObject rootObj, Type rootType) {
            if (rootObj == null) {
                return null;
            }

            if (rootType == Throwable.class || Throwable.class.isAssignableFrom((Class<?>) rootType)) {
                String msg = (String) rootObj.get("detailMessage");
                msg = (msg == null) ? "" : msg;
                try {
                    Constructor<?> ctor = ((Class<?>) rootType).getConstructor(String.class);
                    return (T) ctor.newInstance(msg);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }

            if (rootType == StackTraceElement.class) {
                String className = (String) rootObj.get("className");
                String methodName = (String) rootObj.get("methodName");
                String fileName = (String) rootObj.get("fileName");
                Number line = (Number) rootObj.get("lineNumber");
                int lineNumber = line == null ? -1 : line.intValue();
                return (T) new StackTraceElement(className, methodName, fileName, lineNumber);
            }

            // For any other type just return null – not needed for our test cases.
            return null;
        }

        @Override
        public ReadOptions getReadOptions() { return null; }

        @Override
        public ReferenceTracker getReferences() { return null; }

        @Override
        public Converter getConverter() { return null; }
    }

    /** -----------------------------------------------------------------------
     *  1. Verify that a null {@code detailMessage} in the JSON is converted to an
     *     empty string when the Throwable is instantiated.
     *  --------------------------------------------------------------------- */
    @Test
    public void testNullDetailMessageIsConvertedToEmptyString() {
        // Build the JSON object that mimics the structure expected by the factory.
        JsonObject json = new JsonObject();
        json.put("detailMessage", null);   // explicit null
        // No cause and no stack trace.
        json.put("cause", null);
        json.put("stackTrace", null);

        ThrowableFactory factory = new ThrowableFactory();
        StubResolver resolver = new StubResolver();

        // Use the factory to create a Throwable.
        Throwable result = (Throwable) factory.newInstance(RuntimeException.class, json, resolver);

        // The message should be the empty string, not the literal "null".
        assertEquals("", result.getMessage());
        // No cause should be set.
        assertNull(result.getCause());
        // Stack trace should be empty (default from the constructor).
        assertEquals(0, result.getStackTrace().length);
    }

    /** -----------------------------------------------------------------------
     *  2. Verify that a non‑null cause is correctly attached to the created
     *     Throwable, even when the constructor used by the factory does not
     *     accept a cause argument.
     *  --------------------------------------------------------------------- */
    @Test
    public void testCauseIsAttachedWhenProvided() {
        // --- Build JSON for the cause (a simple IllegalArgumentException) ---
        JsonObject causeJson = new JsonObject();
        causeJson.put("detailMessage", "root cause");
        // The library stores the concrete type in an internal field; for our
        // stub we simply rely on the class being present as the map entry.
        causeJson.put("_type", IllegalArgumentException.class.getName()); // dummy key, not used

        // --- Build the main Throwable JSON ---
        JsonObject mainJson = new JsonObject();
        mainJson.put("detailMessage", "main exception");
        mainJson.put("cause", causeJson);
        mainJson.put("stackTrace", null); // no stack trace for this test

        ThrowableFactory factory = new ThrowableFactory();
        StubResolver resolver = new StubResolver();

        // Create the exception using the factory.
        Throwable result = (Throwable) factory.newInstance(RuntimeException.class, mainJson, resolver);

        // Verify the message of the top‑level exception.
        assertEquals("main exception", result.getMessage());

        // Verify that the cause is present and has the expected message.
        assertNotNull(result.getCause());
        assertEquals("root cause", result.getCause().getMessage());

        // The cause should be an instance of IllegalArgumentException.
        assertTrue(result.getCause() instanceof IllegalArgumentException);
    }

    /** -----------------------------------------------------------------------
     *  3. Verify that a stack trace supplied as an array of {@code JsonObject}
     *     entries is correctly converted into {@link StackTraceElement}
     *     objects and attached to the resulting Throwable.
     *  --------------------------------------------------------------------- */
    @Test
    public void testStackTraceIsConvertedAndSet() {
        // --- Build a single stack‑trace element in JSON form ---
        JsonObject elementJson = new JsonObject();
        elementJson.put("className", "com.example.MyClass");
        elementJson.put("methodName", "myMethod");
        elementJson.put("fileName", "MyClass.java");
        elementJson.put("lineNumber", 42);

        // The stack trace array expected by the factory is an Object[].
        Object[] stackArray = new Object[] { elementJson };

        // --- Build the main Throwable JSON ---
        JsonObject json = new JsonObject();
        json.put("detailMessage", "exception with stack");
        json.put("cause", null);
        json.put("stackTrace", stackArray);

        ThrowableFactory factory = new ThrowableFactory();
        StubResolver resolver = new StubResolver();

        // Create the exception.
        Throwable result = (Throwable) factory.newInstance(RuntimeException.class, json, resolver);

        // Verify the stack trace length.
        StackTraceElement[] trace = result.getStackTrace();
        assertEquals(1, trace.length);

        // Verify the contents of the stack‑trace element.
        StackTraceElement element = trace[0];
        assertEquals("com.example.MyClass", element.getClassName());
        assertEquals("myMethod", element.getMethodName());
        assertEquals("MyClass.java", element.getFileName());
        assertEquals(42, element.getLineNumber());
    }

    /** -----------------------------------------------------------------------
     *  Helper method used by the factory via the default implementation of
     *  {@code gatherRemainingValues}. The default method expects a {@code Set}
     *  of excluded field names; we simply delegate to the static method in
     *  {@code JsonReader.ClassFactory} (the interface provides a default
     *  implementation). This ensures the test class compiles without pulling
     *  in any internal library details.
     *  --------------------------------------------------------------------- */
    private void gatherRemainingValues(Resolver resolver, JsonObject jObj,
                                       List<Object> arguments, Set<String> excluded) {
        // The interface default method is sufficient; we just call it.
        JsonReader.ClassFactory.super.gatherRemainingValues(resolver, jObj, arguments, excluded);
    }
}
