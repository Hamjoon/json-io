package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SBDTest {

    /**
     * Tests the {@link Resolver#toJavaObjects(JsonObject, Type)} method for the
     * normal (non‑reference, non‑finished) conversion path.
     *
     * <p>The test creates a real {@code JsonObject} instance with its
     * {@code isFinished} flag cleared and no target object.  A custom
     * {@code Resolver} subclass overrides {@code createInstance} and
     * {@code traverseJsonObject} so we can verify that those hooks are invoked
     * and that the final returned value is the one produced by
     * {@code traverseJsonObject}.</p>
     *
     * <p>Additionally the test checks that the supplied {@code rootType}
     * is stored on the {@code JsonObject} via {@code setType}.</p>
     */
    @Test
    public void testToJavaObjects() throws Exception {
        // ---------- arrange ----------
        // a simple JsonObject – we use the real class because Resolver accesses the
        //   public field `isFinished` directly (not via a getter).
        JsonObject json = new JsonObject();

        // ensure the object looks like a fresh parse result:
        //   - not a reference
        //   - not finished
        //   - no target object
        //   - no type hint yet
        // The default constructor already gives us these states, but we set the
        //   `isFinished` flag explicitly via reflection to be safe.
        Field finishedField = JsonObject.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        finishedField.setBoolean(json, false);

        // ---------- act ----------
        // custom Resolver that records calls and returns deterministic values
        TestResolver resolver = new TestResolver();

        // use a concrete type as the root hint – e.g. String.class
        Type rootType = String.class;
        Object result = resolver.toJavaObjects(json, rootType);

        // ---------- assert ----------
        // 1. The resolver should have called createInstance (because target was null)
        assertTrue("createInstance should have been invoked", resolver.createCalled);
        // 2. The resolver should have called traverseJsonObject and returned its value
        assertEquals("Result should be the value returned by traverseJsonObject",
                "traversed", result);
        // 3. The JsonObject's type hint must have been set to the supplied root type
        assertEquals("JsonObject type hint must match the supplied root type",
                rootType, json.getType());
    }

    /**
     * A thin subclass of {@link Resolver} that overrides the protected hooks
     * used by {@code toJavaObjects}.  This allows the test to verify that the
     * conversion algorithm reaches those points without needing the full
     * JsonIo machinery.
     */
    private static class TestResolver extends Resolver {
        boolean createCalled = false;

        @Override
        protected Object createInstance(JsonObject obj) {
            createCalled = true;
            // return a dummy instance – its actual value is irrelevant because
            // traverseJsonObject will replace it.
            return new Object();
        }

        @Override
        public <T> T traverseJsonObject(JsonObject obj) {
            // The method under test should return whatever this method returns.
            @SuppressWarnings("unchecked")
            T result = (T) "traversed";
            return result;
        }

        @Override
        public Map<String, JsonObject> getReferences() {
            // No references are needed for this test.
            return Collections.emptyMap();
        }

        @Override
        public Object resolveArray(Type type, List<Object> list) {
            // Not needed for this particular test.
            return null;
        }

        @Override
        public Injector getInjector() {
            // Return a Mockito mock to avoid dealing with Injector's complex constructors.
            return Mockito.mock(Injector.class);
        }
    }
}
