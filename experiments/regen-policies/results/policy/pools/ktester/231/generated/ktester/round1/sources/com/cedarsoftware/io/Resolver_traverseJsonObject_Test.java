package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class Resolver_traverseJsonObject_Test {

    // Mocks for the dependencies required by Resolver
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    private TestResolver resolver;

    // -----------------------------------------------------------------
    private TestResolver testResolver;

    private RecordingResolver recordingResolver;

    // -----------------------------------------------------------------
    static class TestResolver extends Resolver {

        int specificTypeCalls = 0;

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            specificTypeCalls++;
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        @Override
        public void cleanup() {
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
            return null;
        }

        @Override
        public Converter getConverter() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public ReferenceTracker getReferences() {
            return null;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return null;
        }
    }

    // -----------------------------------------------------------------
    static class RecordingResolver extends Resolver {

        final List<Integer> visitedIds = new ArrayList<>();

        RecordingResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type compType) {
            return null;
        }

        @Override
        protected Object resolveArray(java.lang.reflect.Type suggestedType, List<Object> list) {
            return null;
        }

        @Override
        protected void setArrayElement(Object array, int index, Object element) {
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
        }

        @Override
        protected void traverseObject(JsonObject jsonObj) {
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // Record the object's id (using the helper that works across versions)
            visitedIds.add(getJsonObjectId(jsonObj));
            // Push any children (if present)
            List<JsonObject> children = getJsonObjectChildren(jsonObj);
            if (children != null) {
                for (JsonObject child : children) {
                    push(child);
                }
            }
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }

        @Override
        public void cleanup() {
        }

        @Override
        public Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        public Object createInstanceUsingClassFactory(Class c, JsonObject jsonObj) {
            return null;
        }

        @Override
        public Converter getConverter() {
            return null;
        }

        @Override
        public ReadOptions getReadOptions() {
            return null;
        }

        @Override
        public ReferenceTracker getReferences() {
            return null;
        }

        @Override
        public SealedSupplier getSealedSupplier() {
            return null;
        }
    }

    // -----------------------------------------------------------------
    static class ThrowingResolver extends TestResolver {

        ThrowingResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            throw new RuntimeException("forced");
        }
    }

    // -----------------------------------------------------------------
    static class PushThrowingResolver extends TestResolver {

        PushThrowingResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void push(JsonObject jsonObject) {
            throw new IllegalArgumentException("push failure");
        }
    }

    // -----------------------------------------------------------------
    static class PushNullResolver extends TestResolver {

        PushNullResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void push(JsonObject jsonObject) {
            super.push(jsonObject);
            // direct access to the protected stack field
            stack.push(null);
        }
    }

    // -----------------------------------------------------------------
    static class PushWrongTypeResolver extends TestResolver {

        PushWrongTypeResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void push(JsonObject jsonObject) {
            super.push(jsonObject);
            @SuppressWarnings("unchecked")
            Deque // raw access
            raw = (Deque) stack;
            // not a JsonObject
            raw.push(new Object());
        }
    }

    // -----------------------------------------------------------------
    static class ModifyingTargetResolver extends TestResolver {

        ModifyingTargetResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // change the root's target (the jsonObj passed will be the root first)
            try {
                Method setTarget = JsonObject.class.getMethod("setTarget", Object.class);
                setTarget.invoke(jsonObj, "ModifiedDuringTraversal");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            super.traverseSpecificType(jsonObj);
        }
    }

    // -----------------------------------------------------------------
    static class ExceptionalJsonObject extends JsonObject {

        @Override
        public Object getTarget() {
            throw new IllegalStateException("target accessor failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        testResolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        recordingResolver = new RecordingResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    // -----------------------------------------------------------------
    private static JsonObject newJsonObject(int id, boolean isFinished, Object target) {
        JsonObject jo = new JsonObject();
        setJsonObjectId(jo, id);
        setJsonObjectFinished(jo, isFinished);
        setJsonObjectTarget(jo, target);
        return jo;
    }

    private static void setChildren(JsonObject parent, JsonObject... children) {
        setJsonObjectChildren(parent, new ArrayList<>(Arrays.asList(children)));
    }

    /**
     * Helper that sets the {@code id} of a {@code JsonObject} in a version‑agnostic way.
     */
    private static void setJsonObjectId(JsonObject jo, int id) {
        // Prefer a public setter if it exists
        try {
            Method setId = JsonObject.class.getMethod("setId", int.class);
            setId.invoke(jo, id);
            return;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // Fallback: locate any non‑static int field and set it
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (f.getType() == int.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                try {
                    f.setInt(jo, id);
                    return;
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        throw new RuntimeException(new NoSuchFieldException("int id field not found"));
    }

    /**
     * Helper that reads the {@code id} of a {@code JsonObject}.
     */
    private static int getJsonObjectId(JsonObject jo) {
        // Prefer a getter
        try {
            Method getId = JsonObject.class.getMethod("getId");
            return (Integer) getId.invoke(jo);
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // Fallback: first int field
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (f.getType() == int.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                try {
                    return f.getInt(jo);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        throw new RuntimeException(new NoSuchFieldException("int id field not found"));
    }

    /**
     * Helper that sets the {@code isFinished} flag.
     */
    private static void setJsonObjectFinished(JsonObject jo, boolean finished) {
        // Prefer a public setter
        try {
            Method setFinished = JsonObject.class.getMethod("setFinished", boolean.class);
            setFinished.invoke(jo, finished);
            return;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // Fallback: locate any non‑static boolean field
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (f.getType() == boolean.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                try {
                    f.setBoolean(jo, finished);
                    return;
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        throw new RuntimeException(new NoSuchFieldException("boolean isFinished field not found"));
    }

    /**
     * Helper that sets the {@code target} (this method uses the public API).
     */
    private static void setJsonObjectTarget(JsonObject jo, Object target) {
        try {
            Method setTarget = JsonObject.class.getMethod("setTarget", Object.class);
            setTarget.invoke(jo, target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper that sets the children list.
     */
    private static void setJsonObjectChildren(JsonObject parent, List<JsonObject> children) {
        // Prefer setter
        try {
            Method setChildren = JsonObject.class.getMethod("setChildren", List.class);
            setChildren.invoke(parent, children);
            return;
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // Fallback: locate a List field
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    f.set(parent, children);
                    return;
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        throw new RuntimeException(new NoSuchFieldException("children field not found"));
    }

    @Test
    void traverseJsonObject_callsTraverseSpecificTypeWhenNotFinished() {
        JsonObject realRoot = new JsonObject();
        Object expectedTarget = new Object();
        // the library's JsonObject exposes a public setter for the target; the
        // finished flag defaults to false, so we only need to set the target.
        setJsonObjectTarget(realRoot, expectedTarget);
        Object result = resolver.traverseJsonObject(realRoot);
        assertSame(expectedTarget, result);
        assertEquals(1, resolver.specificTypeCalls);
    }

    @Test
    void traverseJsonObject_skipsFinishedRootAndDoesNotCallTraverseSpecificType() {
        JsonObject realRoot = new JsonObject();
        Object expectedTarget = new Object();
        setJsonObjectFinished(realRoot, true);
        setJsonObjectTarget(realRoot, expectedTarget);
        Object result = resolver.traverseJsonObject(realRoot);
        assertSame(expectedTarget, result);
        assertEquals(0, resolver.specificTypeCalls);
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_mixedFinishedFlags() {
        JsonObject child = newJsonObject(99, true, "Child");
        JsonObject root = newJsonObject(3, false, "Root");
        setChildren(root, child);
        Object result = recordingResolver.traverseJsonObject(root);
        assertEquals("Root", result);
        assertEquals(List.of(3), recordingResolver.visitedIds);
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_nullRoot_throwsNPE() {
        assertThrows(NullPointerException.class, () -> testResolver.traverseJsonObject(null));
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_rootTargetNull_returnsNull() {
        JsonObject root = newJsonObject(4, false, null);
        Object result = testResolver.traverseJsonObject(root);
        assertNull(result);
        assertEquals(1, testResolver.specificTypeCalls);
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_multipleNonFinishedObjects_recordsIds() {
        JsonObject child = newJsonObject(11, false, "ChildTarget");
        JsonObject root = newJsonObject(10, false, "RootTarget");
        setChildren(root, child);
        Object result = recordingResolver.traverseJsonObject(root);
        assertEquals("RootTarget", result);
        assertEquals(List.of(10, 11), recordingResolver.visitedIds);
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_rootOnly_recordsSingleId() {
        JsonObject root = newJsonObject(20, false, "RootOnly");
        Object result = recordingResolver.traverseJsonObject(root);
        assertEquals("RootOnly", result);
        assertEquals(List.of(20), recordingResolver.visitedIds);
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_exceptionInTraverseSpecificType_propagates() {
        JsonObject root = newJsonObject(30, false, "WillThrow");
        ThrowingResolver resolver = new ThrowingResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseJsonObject(root));
        assertEquals("forced", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_exceptionInPush_propagates() {
        JsonObject root = newJsonObject(40, false, "Any");
        PushThrowingResolver resolver = new PushThrowingResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> resolver.traverseJsonObject(root));
        assertEquals("push failure", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_duplicateObjectOnStack_recordsTwice() {
        JsonObject root = newJsonObject(50, false, "RootDup");
        // child is the same reference as root
        setChildren(root, root);
        Object result = recordingResolver.traverseJsonObject(root);
        assertEquals("RootDup", result);
        assertEquals(List.of(50, 50), recordingResolver.visitedIds);
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_rootTargetModifiedDuringTraversal_returnsModified() {
        JsonObject root = newJsonObject(60, false, "Initial");
        ModifyingTargetResolver resolver = new ModifyingTargetResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        Object result = resolver.traverseJsonObject(root);
        assertEquals("ModifiedDuringTraversal", result);
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_nullElementOnStack_throwsNPE() {
        JsonObject root = newJsonObject(70, false, "Root");
        PushNullResolver resolver = new PushNullResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        assertThrows(NullPointerException.class, () -> resolver.traverseJsonObject(root));
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_wrongTypeOnStack_throwsClassCastException() {
        JsonObject root = newJsonObject(71, false, "Root");
        PushWrongTypeResolver resolver = new PushWrongTypeResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        assertThrows(ClassCastException.class, () -> resolver.traverseJsonObject(root));
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_rootTargetAccessorThrowsException_propagates() {
        ExceptionalJsonObject root = new ExceptionalJsonObject();
        // set finished flag (using the version‑agnostic helper)
        setJsonObjectFinished(root, false);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> testResolver.traverseJsonObject(root));
        assertEquals("target accessor failure", ex.getMessage());
    }

    /**
     * Helper that retrieves the {@code children} list, if any.
     */
    @SuppressWarnings("unchecked")
    private static List<JsonObject> getJsonObjectChildren(JsonObject jo) {
        // Prefer getter
        try {
            Method getChildren = JsonObject.class.getMethod("getChildren");
            return (List<JsonObject>) getChildren.invoke(jo);
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        // Fallback: look for a field of type List
        for (Field f : JsonObject.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    return (List<JsonObject>) f.get(jo);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return null;
    }
}
