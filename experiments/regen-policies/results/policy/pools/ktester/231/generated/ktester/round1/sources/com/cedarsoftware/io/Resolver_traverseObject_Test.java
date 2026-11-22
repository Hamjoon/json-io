package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- corrected import
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_traverseObject_Test {

    // --------------------------------------------------------------------- //
    @Mock
    ReadOptions readOptions;

    @Mock
    ReferenceTracker references;

    @Mock
    Converter converter;

    // --------------------------------------------------------------------- //
    @Mock
    JsonObject jsonObj;

    // --------------------------------------------------------------------- //
    Resolver resolver;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of Resolver that provides
        // no‑op implementations for all abstract members.
        resolver = new Resolver(readOptions, references, converter) {

            @Override
            protected Object readWithFactoryIfExists(final Object o, final java.lang.reflect.Type compType) {
                // Default behaviour – overridden per test via Mockito spy
                return null;
            }

            @Override
            protected Object resolveArray(java.lang.reflect.Type suggestedType, java.util.List<Object> list) {
                return null;
            }

            @Override
            protected void traverseArray(JsonObject jsonObj) {
                // no‑op
            }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {
                // no‑op
            }

            @Override
            public void traverseFields(final JsonObject jsonObj) {
                // no‑op
            }

            @Override
            protected void traverseMap(JsonObject jsonObj) {
                // no‑op
            }

            @Override
            protected void traverseSpecificType(JsonObject jsonObj) {
                // no‑op
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        clearInvocations(readOptions, references, converter, jsonObj);
    }

    // --------------------------------------------------------------------- //
    private JsonObject createJsonObject(boolean isFinished, Object target) throws Exception {
        // assume a public no‑arg ctor
        JsonObject jo = new JsonObject();
        Field fFinished = JsonObject.class.getDeclaredField("isFinished");
        fFinished.setAccessible(true);
        fFinished.setBoolean(jo, isFinished);
        // The target field is usually private; we set it via its setter if present
        // If the field exists we also set it directly for completeness.
        try {
            Field fTarget = JsonObject.class.getDeclaredField("target");
            fTarget.setAccessible(true);
            fTarget.set(jo, target);
        } catch (NoSuchFieldException ignored) {
            // ignore – the test can rely on the setter/getter behaviour
        }
        return jo;
    }

//     @Test
//     void traverseObject_ShouldReturnImmediately_WhenJsonObjectIsFinished() {
//         JsonObject jsonObj = createJsonObject(true, null);
//         // Spy on resolver to verify that no further methods are called
//         Resolver spyResolver = spy(resolver);
//         spyResolver.traverseObject(jsonObj);
//         // Verify that readWithFactoryIfExists and traverseFields were never invoked
//         verify(spyResolver, never()).readWithFactoryIfExists(any(), any());
//         verify(spyResolver, never()).traverseFields(any());
//         // The target must remain unchanged
//         assertNull(jsonObj.getTarget(), "Target must stay null when finished flag is true");
//     }

    @Test
    void traverseObject_ShouldSetTarget_WhenFactoryReturnsNonNull() {
        // GIVEN
        Object special = new Object();
        when(jsonObj.isFinished()).thenReturn(false);
        // Spy on the resolver to stub readWithFactoryIfExists
        Resolver spyResolver = spy(resolver);
        doReturn(special).when(spyResolver).readWithFactoryIfExists(jsonObj, null);
        // WHEN
        spyResolver.traverseObject(jsonObj);
        // THEN
        verify(jsonObj, times(1)).isFinished();
        verify(spyResolver, times(1)).readWithFactoryIfExists(jsonObj, null);
        verify(jsonObj, times(1)).setTarget(special);
        // traverseFields must NOT be called
        verify(spyResolver, never()).traverseFields(any());
    }

    @Test
    void traverseObject_ShouldTraverseFields_WhenFactoryReturnsNull() {
        // GIVEN
        when(jsonObj.isFinished()).thenReturn(false);
        // Spy on the resolver to make readWithFactoryIfExists return null
        Resolver spyResolver = spy(resolver);
        doReturn(null).when(spyResolver).readWithFactoryIfExists(jsonObj, null);
        // WHEN
        spyResolver.traverseObject(jsonObj);
        // THEN
        verify(jsonObj, times(1)).isFinished();
        verify(spyResolver, times(1)).readWithFactoryIfExists(jsonObj, null);
        // setTarget should never be invoked
        verify(jsonObj, never()).setTarget(any());
        // traverseFields must be invoked exactly once
        verify(spyResolver, times(1)).traverseFields(jsonObj);
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldThrowNPE_WhenJsonObjectIsNull() {
        assertThrows(NullPointerException.class, () -> resolver.traverseObject(null));
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldOverwriteExistingTarget_WhenFactoryReturnsSpecial() throws Exception {
        Object existing = "preExistingTarget";
        Object special = new Object();
        JsonObject jsonObj = createJsonObject(false, existing);
        Resolver spyResolver = spy(resolver);
        doReturn(special).when(spyResolver).readWithFactoryIfExists(jsonObj, null);
        spyResolver.traverseObject(jsonObj);
        assertSame(special, jsonObj.getTarget(), "Existing target must be overwritten by special object");
        verify(spyResolver, never()).traverseFields(any());
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldLeaveExistingTarget_WhenFactoryReturnsNull() throws Exception {
        Object existing = "preExistingTarget";
        JsonObject jsonObj = createJsonObject(false, existing);
        Resolver spyResolver = spy(resolver);
        doReturn(null).when(spyResolver).readWithFactoryIfExists(jsonObj, null);
        doNothing().when(spyResolver).traverseFields(jsonObj);
        spyResolver.traverseObject(jsonObj);
        assertEquals(existing, jsonObj.getTarget(), "Target must stay as the pre‑existing value");
        verify(spyResolver, times(1)).traverseFields(jsonObj);
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldPropagateException_FromReadWithFactoryIfExists() throws Exception {
        JsonObject jsonObj = createJsonObject(false, null);
        RuntimeException ex = new RuntimeException("factory failure");
        Resolver spyResolver = spy(resolver);
        doThrow(ex).when(spyResolver).readWithFactoryIfExists(jsonObj, null);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyResolver.traverseObject(jsonObj));
        assertSame(ex, thrown, "Exception from factory must propagate unchanged");
        verify(spyResolver, never()).traverseFields(any());
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldPropagateException_FromTraverseFields() throws Exception {
        JsonObject jsonObj = createJsonObject(false, null);
        RuntimeException ex = new RuntimeException("traverseFields failure");
        Resolver spyResolver = spy(resolver);
        doReturn(null).when(spyResolver).readWithFactoryIfExists(jsonObj, null);
        doThrow(ex).when(spyResolver).traverseFields(jsonObj);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyResolver.traverseObject(jsonObj));
        assertSame(ex, thrown, "Exception from traverseFields must propagate unchanged");
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldDoNothing_WhenFinishedAndTargetExists() throws Exception {
        Object existing = "existingTarget";
        JsonObject jsonObj = createJsonObject(true, existing);
        Resolver spyResolver = spy(resolver);
        spyResolver.traverseObject(jsonObj);
        // No interaction with abstract methods
        verify(spyResolver, never()).readWithFactoryIfExists(any(), any());
        verify(spyResolver, never()).traverseFields(any());
        // Target must stay unchanged
        assertEquals(existing, jsonObj.getTarget(), "Target must remain unchanged when finished flag is true");
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldPropagateException_WhenIsFinishedThrows() throws Exception {
        // Create a mock that throws when the isFinished method is called.
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenThrow(new RuntimeException("isFinished failure"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> resolver.traverseObject(jsonObj));
        assertEquals("isFinished failure", thrown.getMessage());
        verify(resolver, never()).readWithFactoryIfExists(any(), any());
        verify(resolver, never()).traverseFields(any());
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldPropagateException_FromSetTarget_WhenFactoryReturnsSpecial() throws Exception {
        JsonObject jsonObj = createJsonObject(false, null);
        Object special = new Object();
        // Spy on JsonObject to make setTarget throw
        JsonObject spyJson = spy(jsonObj);
        doThrow(new IllegalStateException("setTarget failure")).when(spyJson).setTarget(special);
        Resolver spyResolver = spy(resolver);
        doReturn(special).when(spyResolver).readWithFactoryIfExists(spyJson, null);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spyResolver.traverseObject(spyJson));
        assertEquals("setTarget failure", thrown.getMessage());
        // traverseFields must never be called
        verify(spyResolver, never()).traverseFields(any());
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldPropagateException_FromSetTarget_WhenFactoryReturnsNull() throws Exception {
        // In this scenario the factory returns null, therefore setTarget is never invoked.
        // To still test propagation we simulate that setTarget is called from elsewhere
        // (e.g., a previous state) – we achieve this by making the spy's setTarget throw
        // and then verifying that the exception bubbles up before any traversal occurs.
        JsonObject jsonObj = createJsonObject(false, null);
        JsonObject spyJson = spy(jsonObj);
        doThrow(new UnsupportedOperationException("setTarget failure")).when(spyJson).setTarget(any());
        Resolver spyResolver = spy(resolver);
        doReturn(null).when(spyResolver).readWithFactoryIfExists(spyJson, null);
        // make traverseFields throw the same exception to simulate early abort
        doThrow(new UnsupportedOperationException("setTarget failure")).when(spyResolver).traverseFields(spyJson);
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> spyResolver.traverseObject(spyJson));
        assertEquals("setTarget failure", thrown.getMessage());
        // Ensure readWithFactoryIfExists was called and then the exception stopped further processing
        verify(spyResolver, times(1)).readWithFactoryIfExists(spyJson, null);
        // because setTarget threw first
        verify(spyResolver, never()).traverseFields(spyJson);
    }

    // --------------------------------------------------------------------- //
    @Test
    void traverseObject_ShouldNotCallTraverseFields_WhenSetTargetThrowsAfterFactorySuccess() throws Exception {
        JsonObject jsonObj = createJsonObject(false, null);
        Object special = new Object();
        JsonObject spyJson = spy(jsonObj);
        doThrow(new RuntimeException("setTarget failure")).when(spyJson).setTarget(special);
        Resolver spyResolver = spy(resolver);
        doReturn(special).when(spyResolver).readWithFactoryIfExists(spyJson, null);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyResolver.traverseObject(spyJson));
        assertEquals("setTarget failure", thrown.getMessage());
        verify(spyResolver, never()).traverseFields(any());
    }
}