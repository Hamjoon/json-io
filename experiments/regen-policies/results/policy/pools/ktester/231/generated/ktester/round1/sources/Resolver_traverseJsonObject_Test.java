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
            try {
                Field idField = JsonObject.class.getDeclaredField("id");
                idField.setAccessible(true);
                visitedIds.add(idField.getInt(jsonObj));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            // push any children (if the JsonObject has a "children" list)
            try {
                Field childrenField = JsonObject.class.getDeclaredField("children");
                childrenField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<JsonObject> children = (List<JsonObject>) childrenField.get(jsonObj);
                if (children != null) {
                    for (JsonObject child : children) {
                        push(child);
                    }
                }
            } catch (NoSuchFieldException ignored) {
                // library version without a children field – nothing to push
            } catch (Exception e) {
                throw new RuntimeException(e);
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
        // Create a fresh resolver for each test
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        testResolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        recordingResolver = new RecordingResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    // -----------------------------------------------------------------
    private static JsonObject newJsonObject(int id, boolean isFinished, Object target) {
        // assume public no‑arg ctor
        JsonObject jo = new JsonObject();
        try {
            Field idField = JsonObject.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.setInt(jo, id);
            Field finishedField = JsonObject.class.getDeclaredField("isFinished");
            finishedField.setAccessible(true);
            finishedField.setBoolean(jo, isFinished);
            Method setTarget = JsonObject.class.getMethod("setTarget", Object.class);
            setTarget.invoke(jo, target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return jo;
    }

    private static void setChildren(JsonObject parent, JsonObject... children) {
        try {
            Field childrenField = JsonObject.class.getDeclaredField("children");
            childrenField.setAccessible(true);
            List<JsonObject> list = new ArrayList<>(Arrays.asList(children));
            childrenField.set(parent, list);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void traverseJsonObject_callsTraverseSpecificTypeWhenNotFinished() {
        // Arrange
        JsonObject realRoot = new JsonObject();
        Object expectedTarget = new Object();
        realRoot.isFinished = false;
        realRoot.setTarget(expectedTarget);
        // Act
        Object result = resolver.traverseJsonObject(realRoot);
        // Assert
        assertSame(expectedTarget, result, "Returned target should be the root's target");
        assertEquals(1, resolver.specificTypeCalls, "traverseSpecificType should be invoked exactly once for a non‑finished root");
    }

    @Test
    void traverseJsonObject_skipsFinishedRootAndDoesNotCallTraverseSpecificType() {
        // Arrange
        JsonObject realRoot = new JsonObject();
        Object expectedTarget = new Object();
        realRoot.isFinished = true;
        realRoot.setTarget(expectedTarget);
        // Act
        Object result = resolver.traverseJsonObject(realRoot);
        // Assert
        assertSame(expectedTarget, result, "When root is already finished, the method should return its target directly");
        assertEquals(0, resolver.specificTypeCalls, "traverseSpecificType must not be called for a finished root");
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_mixedFinishedFlags() {
        JsonObject child = newJsonObject(99, true, "Child");
        JsonObject root = newJsonObject(3, false, "Root");
        setChildren(root, child);
        // Use a RecordingResolver that also pushes children (but child is finished)
        Object result = recordingResolver.traverseJsonObject(root);
        assertEquals("Root", result);
        assertEquals(List.of(3), recordingResolver.visitedIds, "Only the non‑finished root should be recorded");
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_nullRoot_throwsNPE() {
        assertThrows(NullPointerException.class, () -> testResolver.traverseJsonObject(null), "Passing null should raise NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_rootTargetNull_returnsNull() {
        JsonObject root = newJsonObject(4, false, null);
        Object result = testResolver.traverseJsonObject(root);
        assertNull(result, "When the root target is null the method should return null");
        assertEquals(1, testResolver.specificTypeCalls, "traverseSpecificType should still be invoked for a non‑finished root");
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_multipleNonFinishedObjects_recordsIds() {
        JsonObject child = newJsonObject(11, false, "ChildTarget");
        JsonObject root = newJsonObject(10, false, "RootTarget");
        setChildren(root, child);
        Object result = recordingResolver.traverseJsonObject(root);
        assertEquals("RootTarget", result);
        assertEquals(List.of(10, 11), recordingResolver.visitedIds, "Both root and child should be processed in order");
    }

    // -----------------------------------------------------------------
    @Test
    void traverseJsonObject_rootOnly_recordsSingleId() {
        JsonObject root = newJsonObject(20, false, "RootOnly");
        Object result = recordingResolver.traverseJsonObject(root);
        assertEquals("RootOnly", result);
        assertEquals(List.of(20), recordingResolver.visitedIds, "Only the root id should be recorded");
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
        // child is the same reference as root (duplicate)
        setChildren(root, root);
        Object result = recordingResolver.traverseJsonObject(root);
        assertEquals("RootDup", result);
        assertEquals(List.of(50, 50), recordingResolver.visitedIds, "Duplicate entry should cause two recordings");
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
        try {
            Field finished = JsonObject.class.getDeclaredField("isFinished");
            finished.setAccessible(true);
            finished.setBoolean(root, false);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> testResolver.traverseJsonObject(root));
        assertEquals("target accessor failure", ex.getMessage());
    }
}
