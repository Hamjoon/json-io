package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_toJavaObjects_Test {

    /**
     * The concrete resolver used in the tests.
     */
    private TestResolver resolver;

    /**
     * Mocked collaborators required by the Resolver constructor.
     */
    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    /**
     * A mock JsonObject used in several test cases.
     */
    @Mock
    private JsonObject mockJsonObject;

    /**
     * A second mock JsonObject used when the first one is a reference.
     */
    @Mock
    private JsonObject mockReferencedObject;

    /**
     * Simple concrete subclass that satisfies the abstract contract.
     */
    private static class TestResolver extends Resolver {

        TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // no‑op for tests
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
            return o;
        }

        @Override
        protected void traverseArray(JsonObject jsonObj) {
            // no‑op for tests
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            // no‑op for tests
        }

        @Override
        public void traverseFields(JsonObject jsonObj) {
            // no‑op for tests
        }

        @Override
        public <T> T traverseJsonObject(JsonObject root) {
            // no‑op for tests – overridden in individual test cases when needed
            return null;
        }

        @Override
        protected void traverseMap(JsonObject jsonObj) {
            // no‑op for tests
        }

        @Override
        public void traverseSpecificType(JsonObject jsonObj) {
            // no‑op for tests
        }

        @Override
        public boolean valueToTarget(JsonObject jsonObject) {
            return false;
        }
    }

    /**
     * Dummy class used for successful instance creation.
     */
    private static class MyClass {
    }

    /**
     * Dummy abstract class used to provoke an instantiation failure.
     */
    private static abstract class AbstractClass {
    }

    /**
     * Dummy interface used to provoke an instantiation failure.
     */
    private interface MyInterface {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete resolver with the mocked collaborators.
        resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @Test
    void toJavaObjects_returnsNullWhenRootObjectIsNull() {
        // GIVEN
        JsonObject nullRoot = null;
        // WHEN
        Object result = resolver.toJavaObjects(nullRoot, String.class);
        // THEN
        assertNull(result, "When the supplied JsonObject is null the method must return null.");
    }

    @Test
    void toJavaObjects_returnsTargetWhenRootIsFinished() {
        // GIVEN – a real JsonObject whose target is already set and marked finished.
        JsonObject finishedObj = spy(new JsonObject());
        when(finishedObj.isReference()).thenReturn(false);
        String expected = "the‑target";
        // Use the public API to set the target and the finished flag.
        finishedObj.setFinishedTarget(expected, true);
        // WHEN
        Object actual = resolver.toJavaObjects(finishedObj, String.class);
        // THEN
        assertSame(expected, actual, "If the JsonObject reports isFinished, its target must be returned.");
    }

    @Test
    void toJavaObjects_resolvesReferenceAndReturnsTarget() {
        // GIVEN – the root object is a reference.
        when(mockJsonObject.isReference()).thenReturn(true);
        // The reference resolves to a *real* JsonObject that already holds a target.
        JsonObject referenced = new JsonObject();
        // mark as finished
        referenced.isFinished = true;
        Integer expected = Integer.valueOf(42);
        referenced.setFinishedTarget(expected, true);
        when(mockReferenceTracker.get(mockJsonObject)).thenReturn(referenced);
        // WHEN
        Object actual = resolver.toJavaObjects(mockJsonObject, Integer.class);
        // THEN
        assertSame(expected, actual, "When the root JsonObject is a reference, the resolver must follow the reference and return the target of the referred object.");
    }

    @Test
    void toJavaObjects_createsInstanceWhenTargetIsNull_andTraverses() {
        // GIVEN – a JsonObject without a target and not finished.
        JsonObject jsonObject = spy(new JsonObject());
        when(jsonObject.isReference()).thenReturn(false);
        jsonObject.isFinished = false;
        when(jsonObject.getTarget()).thenReturn(null);
        // Spy the resolver so we can stub protected methods.
        TestResolver spyResolver = spy(resolver);
        MyClass created = new MyClass();
        // createInstance returns a new MyClass instance.
        doReturn(created).when(spyResolver).createInstance(jsonObject);
        // After creation the object is still not finished, so traverseJsonObject should be called.
        doReturn(created).when(spyResolver).traverseJsonObject(jsonObject);
        // WHEN
        MyClass result = spyResolver.toJavaObjects(jsonObject, MyClass.class);
        // THEN
        assertSame(created, result, "The instance returned by traverseJsonObject should be the final result.");
        verify(spyResolver, times(1)).createInstance(jsonObject);
        verify(spyResolver, times(1)).traverseJsonObject(jsonObject);
    }

    @Test
    void toJavaObjects_factoryCreatesAndMarksFinished_returnsInstanceDirectly() {
        // GIVEN – a JsonObject without a target.
        JsonObject jsonObject = spy(new JsonObject());
        when(jsonObject.isReference()).thenReturn(false);
        jsonObject.isFinished = false;
        when(jsonObject.getTarget()).thenReturn(null);
        // Spy the resolver.
        TestResolver spyResolver = spy(resolver);
        MyClass created = new MyClass();
        // createInstance sets the finished flag and returns the instance.
        doAnswer(invocation -> {
            JsonObject jo = invocation.getArgument(0);
            // simulate factory that finished the object
            jo.isFinished = true;
            return created;
        }).when(spyResolver).createInstance(jsonObject);
        // WHEN
        MyClass result = spyResolver.toJavaObjects(jsonObject, MyClass.class);
        // THEN
        assertSame(created, result, "When the factory marks the JsonObject as finished, the instance must be returned directly.");
        verify(spyResolver, times(1)).createInstance(jsonObject);
        verify(spyResolver, never()).traverseJsonObject(any());
    }

    @Test
    void toJavaObjects_nullRootClassThrowsNPE() {
        // GIVEN – a valid JsonObject.
        JsonObject jsonObject = spy(new JsonObject());
        when(jsonObject.isReference()).thenReturn(false);
        jsonObject.isFinished = false;
        when(jsonObject.getTarget()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> resolver.toJavaObjects(jsonObject, null), "Passing a null root Class should cause a NullPointerException when setHintType(null) is invoked.");
    }

    @Test
    void toJavaObjects_missingReferenceThrowsNPE() {
        // GIVEN – root object claims to be a reference but the tracker returns null.
        when(mockJsonObject.isReference()).thenReturn(true);
        when(mockReferenceTracker.get(mockJsonObject)).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> resolver.toJavaObjects(mockJsonObject, MyClass.class), "If a reference cannot be resolved, a NullPointerException is expected when the code later accesses the dereferenced object.");
    }

    @Test
    void toJavaObjects_createInstanceFailurePropagatesRuntimeException() {
        // GIVEN – a JsonObject without a target.
        JsonObject jsonObject = spy(new JsonObject());
        when(jsonObject.isReference()).thenReturn(false);
        jsonObject.isFinished = false;
        when(jsonObject.getTarget()).thenReturn(null);
        // Spy resolver and force createInstance to throw.
        TestResolver spyResolver = spy(resolver);
        doThrow(new RuntimeException("cannot instantiate abstract class")).when(spyResolver).createInstance(jsonObject);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyResolver.toJavaObjects(jsonObject, AbstractClass.class));
        assertEquals("cannot instantiate abstract class", ex.getMessage());
    }

    @Test
    void toJavaObjects_createInstanceForInterfacePropagatesRuntimeException() {
        // GIVEN – a JsonObject without a target.
        JsonObject jsonObject = spy(new JsonObject());
        when(jsonObject.isReference()).thenReturn(false);
        jsonObject.isFinished = false;
        when(jsonObject.getTarget()).thenReturn(null);
        // Spy resolver and force createInstance to throw.
        TestResolver spyResolver = spy(resolver);
        doThrow(new RuntimeException("cannot instantiate interface")).when(spyResolver).createInstance(jsonObject);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spyResolver.toJavaObjects(jsonObject, MyInterface.class));
        assertEquals("cannot instantiate interface", ex.getMessage());
    }
}
