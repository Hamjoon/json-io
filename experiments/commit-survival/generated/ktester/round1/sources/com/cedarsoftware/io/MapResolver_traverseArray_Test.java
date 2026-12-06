import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapResolver_traverseArray_Test {

    // ----------------------------------------------------------------------
    @Mock
//     ReadOptions mockReadOptions;

    @Mock
//     ReferenceTracker mockReferenceTracker;

    @Mock
//     Converter mockConverter;

    /**
     * Instance of the concrete testable subclass.
     */
//     TestableMapResolver resolver;

    /**
     * A plain JsonObject used as the argument to the method under test.
     */
//     JsonObject jsonObject;

//     class RecordingResolver extends OverridingMapResolver {

//         final List<JsonObject> received = new ArrayList<>();

//         RecordingResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

//         @Override
//         protected void traverseCollection(JsonObject jsonObj) {
//             received.add(jsonObj);
//         }
    }

//     class RecordingResolver extends OverridingMapResolver {

        final List<JsonObject> received = new ArrayList<>();

        RecordingResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            received.add(jsonObj);
        }
    }

    // The protected {@code traverseCollection} method is inherited unchanged.
//     static class TestableMapResolver extends MapResolver {

//         TestableMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        /**
         * Public wrapper used by the test to invoke the protected method.
         */
//         void invokeTraverseArray(JsonObject jsonObj) {
//             super.traverseArray(jsonObj);
//         }
    }

    // no extra behaviour – just a distinct type
//     static class MyCustomJsonObject extends JsonObject {
    }

    // ----------------------------------------------------------------------
    static class MyUncheckedException extends RuntimeException {

        MyUncheckedException(String msg) {
            super(msg);
        }
    }

    /**
     * Subclass that allows tests to override {@code traverseCollection}
     * with custom behaviour (e.g., throwing, mutating, recording).
     */
//     static class OverridingMapResolver extends MapResolver {

//         OverridingMapResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        // The default implementation simply delegates to the real
        // MapResolver implementation – tests will override this method as needed.
//         @Override
//         protected void traverseCollection(JsonObject jsonObj) {
//             super.traverseCollection(jsonObj);
//         }
    }

//     class RecordingResolver extends OverridingMapResolver {

        final List<JsonObject> received = new ArrayList<>();

        RecordingResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }

        @Override
        protected void traverseCollection(JsonObject jsonObj) {
            received.add(jsonObj);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test – the constructor is protected,
        // but we can call it from the package‑private subclass defined below.
        resolver = new TestableMapResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        // default, empty JsonObject is sufficient
//         jsonObject = new JsonObject();
    }

//     private static Stream<JsonObject> delegateCallProvider() {
//         JsonObject mockJsonObject = mock(JsonObject.class);
//         // truly empty
//         JsonObject emptyJsonObject = new JsonObject();
//         return Stream.of(mockJsonObject, emptyJsonObject);
//     }

    // ----------------------------------------------------------------------
    @Test
    void traverseArray_delegatesToTraverseCollection() {
        // Arrange – spy on the resolver to capture the protected call
        TestableMapResolver spyResolver = spy(resolver);
        // Act – invoke the wrapper that calls the protected method
        spyResolver.invokeTraverseArray(jsonObject);
        // Assert – verify that traverseCollection was called exactly once with the same argument
        verify(spyResolver, times(1)).traverseCollection(jsonObject);
        // No other interactions should have occurred on the spy
        verifyNoMoreInteractions(spyResolver);
    }

    // ----------------------------------------------------------------------
    @Test
    void traverseArray_nullInput_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseArray(null), "Calling traverseArray with null should throw NullPointerException");
    }

    // ----------------------------------------------------------------------
//     @Test
//     void traverseArray_whenTraverseCollectionThrowsRuntimeException_propagatesIt() {
//         // Arrange – resolver that throws IllegalStateException from traverseCollection
//         OverridingMapResolver throwingResolver = new OverridingMapResolver(mockReadOptions, mockReferenceTracker, mockConverter) {
// 
//             @Override
//             protected void traverseCollection(JsonObject jsonObj) {
//                 throw new IllegalStateException("delegate failure");
//             }
//         };
//         // Act & Assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> throwingResolver.invokeTraverseArray(new JsonObject()));
//         assertEquals("delegate failure", ex.getMessage());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void traverseArray_stateMutation_isVisibleAfterCall() {
//         // Arrange – resolver that marks the JsonObject
//         OverridingMapResolver mutatingResolver = new OverridingMapResolver(mockReadOptions, mockReferenceTracker, mockConverter) {
// 
//             @Override
//             protected void traverseCollection(JsonObject jsonObj) {
//                 // JsonObject behaves like a Map; we use put directly.
//                 ((Map<String, Object>) jsonObj).put("traversed", Boolean.TRUE);
//             }
//         };
//         JsonObject obj = new JsonObject();
//         // Act
//         mutatingResolver.invokeTraverseArray(obj);
//         // Assert – the flag must be present and true
//         assertTrue(((Map<?, ?>) obj).containsKey("traversed"));
//         assertEquals(Boolean.TRUE, ((Map<?, ?>) obj).get("traversed"));
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void traverseArray_multipleInvocations_delegateCalledEachTime() {
//         // Arrange – resolver that records received instances
//         class RecordingResolver extends OverridingMapResolver {
// 
//             final List<JsonObject> received = new ArrayList<>();
// 
//             RecordingResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
//                 super(ro, rt, c);
//             }
// 
//             @Override
//             protected void traverseCollection(JsonObject jsonObj) {
//                 received.add(jsonObj);
//             }
//         }
//         RecordingResolver recResolver = new RecordingResolver(mockReadOptions, mockReferenceTracker, mockConverter);
//         JsonObject reusable = new JsonObject();
//         // Act – call twice
//         recResolver.invokeTraverseArray(reusable);
//         recResolver.invokeTraverseArray(reusable);
//         // Assert
//         assertEquals(2, recResolver.received.size(), "traverseCollection should have been called twice");
//         assertSame(reusable, recResolver.received.get(0), "first call must receive the original instance");
//         assertSame(reusable, recResolver.received.get(1), "second call must receive the same instance");
//     }

//     @Test
//     void traverseArray_subclassJsonObject_isPassedUnchanged() {
//         // Arrange – spy resolver
//         TestableMapResolver spyResolver = spy(resolver);
//         MyCustomJsonObject custom = new MyCustomJsonObject();
//         // Act
//         spyResolver.invokeTraverseArray(custom);
//         // Assert
//         verify(spyResolver, times(1)).traverseCollection(custom);
//         verifyNoMoreInteractions(spyResolver);
//     }

    // ----------------------------------------------------------------------
    @Test
    void traverseArray_jsonObjectWithNullField_delegatesWithoutNPE() {
        // Arrange – put a null value inside the JsonObject
        jsonObject.put("nullKey", null);
        TestableMapResolver spyResolver = spy(resolver);
        // Act
        spyResolver.invokeTraverseArray(jsonObject);
        // Assert – delegate called once, no exception thrown
        verify(spyResolver, times(1)).traverseCollection(jsonObject);
        verifyNoMoreInteractions(spyResolver);
    }

    // ----------------------------------------------------------------------
//     @Test
//     void traverseArray_whenTraverseCollectionThrowsError_propagatesIt() {
//         OverridingMapResolver errorResolver = new OverridingMapResolver(mockReadOptions, mockReferenceTracker, mockConverter) {
// 
//             @Override
//             protected void traverseCollection(JsonObject jsonObj) {
//                 throw new AssertionError("assertion failed");
//             }
//         };
//         AssertionError err = assertThrows(AssertionError.class, () -> errorResolver.invokeTraverseArray(new JsonObject()));
//         assertEquals("assertion failed", err.getMessage());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void traverseArray_whenTraverseCollectionThrowsIllegalArgumentException_propagatesIt() {
//         OverridingMapResolver iaeResolver = new OverridingMapResolver(mockReadOptions, mockReferenceTracker, mockConverter) {
// 
//             @Override
//             protected void traverseCollection(JsonObject jsonObj) {
//                 throw new IllegalArgumentException("bad argument");
//             }
//         };
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> iaeResolver.invokeTraverseArray(new JsonObject()));
//         assertEquals("bad argument", ex.getMessage());
//     }

    // ----------------------------------------------------------------------
//     @Test
//     void traverseArray_whenTraverseCollectionThrowsNullPointerException_propagatesIt() {
//         OverridingMapResolver npeResolver = new OverridingMapResolver(mockReadOptions, mockReferenceTracker, mockConverter) {
// 
//             @Override
//             protected void traverseCollection(JsonObject jsonObj) {
//                 throw new NullPointerException("internal NPE");
//             }
//         };
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> npeResolver.invokeTraverseArray(new JsonObject()));
//         assertEquals("internal NPE", ex.getMessage());
//     }

//     @Test
//     void traverseArray_whenTraverseCollectionThrowsCustomUncheckedException_propagatesIt() {
//         OverridingMapResolver customResolver = new OverridingMapResolver(mockReadOptions, mockReferenceTracker, mockConverter) {
// 
//             @Override
//             protected void traverseCollection(JsonObject jsonObj) {
//                 throw new MyUncheckedException("custom unchecked");
//             }
//         };
//         MyUncheckedException ex = assertThrows(MyUncheckedException.class, () -> customResolver.invokeTraverseArray(new JsonObject()));
//         assertEquals("custom unchecked", ex.getMessage());
//     }
}