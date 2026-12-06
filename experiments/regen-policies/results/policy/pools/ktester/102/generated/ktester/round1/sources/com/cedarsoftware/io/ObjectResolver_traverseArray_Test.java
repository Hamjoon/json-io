import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_traverseArray_Test {

    /**
     * Dependencies required by {@link ObjectResolver}.
     */
    private ReadOptions readOptions;

    private ReferenceTracker referenceTracker;

    private Converter converter;

    /**
     * The class under test – a concrete subclass that simply forwards the protected constructor.
     */
    private ObjectResolver resolver;

    /**
     * Simple concrete subclass used to instantiate {@link ObjectResolver}.
     */
    class TestObjectResolver extends ObjectResolver {

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter c) {
            super(ro, rt, c);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create mocks for the collaborators
        readOptions = mock(ReadOptions.class);
        referenceTracker = mock(ReferenceTracker.class);
        converter = mock(Converter.class);
        // instantiate the resolver (spied so we can stub/verify protected methods)
        resolver = spy(new TestObjectResolver(readOptions, referenceTracker, converter));
        // default stubbing for helpers that are not the focus of the tests
        doReturn(readOptions).when(resolver).getReadOptions();
        doReturn(referenceTracker).when(resolver).getReferences();
//         doReturn(null).when(resolver).readWithFactoryIfExists(any(), any(Type.class));
//         doReturn(null).when(resolver).createInstance(any(JsonObject.class));
        doNothing().when(resolver).push(any(JsonObject.class));
        // default behaviour for setArrayElement – write into the real array
        doAnswer(invocation -> {
            Object array = invocation.getArgument(0);
            int idx = invocation.getArgument(1);
            Object val = invocation.getArgument(2);
            Array.set(array, idx, val);
            return null;
//         }).when(resolver).setArrayElement(any(), anyInt(), any());
    }

    /**
     * Returns the size of the internal {@code unresolvedRefs} collection via reflection.
     */
    private int unresolvedRefsSize() throws Exception {
        Field f = Resolver.class.getDeclaredField("unresolvedRefs");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<?> col = (Collection<?>) f.get(resolver);
        return col.size();
    }

    /**
     * Provides arguments for the parameterised “simple copy” test.
     */
    private static Stream<Arguments> simpleCopyProvider() {
        return Stream.of(Arguments.of(new Integer[] {}, new Object[] { 1, 2, 3 }, Integer[].class), Arguments.of(new String[] { "a", "b" }, new Object[] { "x", "y" }, String[].class));
    }

    /**
     * Verifies that {@code traverseArray} correctly copies simple, non‑null elements
     * from the {@link JsonObject} into the target array.
     */
//     @Test
//     void testTraverseArrayCopiesSimpleElements() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Integer[] targetArray = new Integer[2];
//         Object[] jsonItems = new Object[] { 1, 2 };
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(jsonItems.length);
//         when(jsonObj.getTarget()).thenReturn(targetArray);
//         when(jsonObj.getItems()).thenReturn(jsonItems);
//         when(jsonObj.getType()).thenReturn(Integer[].class);
//         doNothing().when(jsonObj).clear();
//         resolver.traverseArray(jsonObj);
//         assertArrayEquals(new Integer[] { 1, 2 }, targetArray, "The target array should contain the elements supplied by JsonObject");
//         verify(jsonObj).setFinished();
//         verify(jsonObj).clear();
//         verify(resolver, times(2)).setArrayElement(eq(targetArray), anyInt(), any());
//     }

    /**
     * Verifies handling of {@code null} elements and the early‑exit when the
     * JsonObject reports {@code isFinished == true}.
     */
//     @Test
//     void testTraverseArrayHandlesNullAndFinishedFlag() {
//         JsonObject finishedObj = mock(JsonObject.class);
//         when(finishedObj.isFinished()).thenReturn(true);
//         resolver.traverseArray(finishedObj);
//         verify(finishedObj, never()).setFinished();
//         verify(finishedObj, never()).size();
//         verify(resolver, never()).setArrayElement(any(), anyInt(), any());
//     }

//     @Test
//     void earlyExitWhenSizeIsZero() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(0);
//         when(jsonObj.getTarget()).thenReturn(new int[0]);
//         when(jsonObj.getType()).thenReturn(int[].class);
//         resolver.traverseArray(jsonObj);
//         verify(jsonObj).setFinished();
//         verify(jsonObj, never()).clear();
//         verify(resolver, never()).setArrayElement(any(), anyInt(), any());
//     }

//     @Test
//     void elementIsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         String[] target = new String[1];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { null });
//         when(jsonObj.getType()).thenReturn(String[].class);
//         doNothing().when(jsonObj).clear();
//         resolver.traverseArray(jsonObj);
//         assertNull(target[0]);
//         verify(resolver).setArrayElement(eq(target), eq(0), isNull());
//     }

//     @Test
//     void factoryCreatesSpecialObjectAndEnumConversion() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         MyEnum[] target = new MyEnum[1];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { "SPECIAL_VALUE" });
//         when(jsonObj.getType()).thenReturn(MyEnum[].class);
//         doNothing().when(jsonObj).clear();
//         doReturn("SPECIAL_VALUE").when(resolver).readWithFactoryIfExists(eq("SPECIAL_VALUE"), any(Type.class));
//         resolver.traverseArray(jsonObj);
//         assertEquals(MyEnum.SPECIAL_VALUE, target[0]);
//     }

//     @Test
//     void charArrayEmptyInnerArray() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         char[][] target = new char[1][];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { new Object[0] });
//         when(jsonObj.getType()).thenReturn(char[][].class);
//         doNothing().when(jsonObj).clear();
//         resolver.traverseArray(jsonObj);
//         assertNotNull(target[0]);
//         assertEquals(0, target[0].length);
//     }

//     @Test
//     void charArrayNonEmptyInnerArray() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         char[][] target = new char[1][];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { new Object[] { "hello" } });
//         when(jsonObj.getType()).thenReturn(char[][].class);
//         doNothing().when(jsonObj).clear();
//         resolver.traverseArray(jsonObj);
//         assertArrayEquals(new char[] { 'h', 'e', 'l', 'l', 'o' }, target[0]);
//     }

//     @Test
//     void elementIsNestedArrayNonChar() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         int[][] target = new int[1][];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { new Object[] { 1, 2, 3 } });
//         when(jsonObj.getType()).thenReturn(int[][].class);
//         doNothing().when(jsonObj).clear();
//         doAnswer(inv -> new int[] { 1, 2, 3 }).when(resolver).createInstance(any(JsonObject.class));
//         resolver.traverseArray(jsonObj);
//         assertArrayEquals(new int[] { 1, 2, 3 }, target[0]);
//         verify(resolver).push(any(JsonObject.class));
//     }

//     @Test
//     void jsonObjectElementWithReferenceIdTargetPresent() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         String[] target = new String[1];
//         JsonObject refJson = mock(JsonObject.class);
//         JsonObject element = mock(JsonObject.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { element });
//         when(jsonObj.getType()).thenReturn(String[].class);
//         doNothing().when(jsonObj).clear();
//         when(element.getReferenceId()).thenReturn(42L);
//         when(referenceTracker.getOrThrow(42L)).thenReturn(refJson);
//         when(refJson.getTarget()).thenReturn("resolved");
//         resolver.traverseArray(jsonObj);
//         assertEquals("resolved", target[0]);
//         assertEquals(0, unresolvedRefsSize());
//     }

//     @Test
//     void jsonObjectElementWithReferenceIdTargetMissing() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         String[] target = new String[1];
//         JsonObject refJson = mock(JsonObject.class);
//         JsonObject element = mock(JsonObject.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { element });
//         when(jsonObj.getType()).thenReturn(String[].class);
//         doNothing().when(jsonObj).clear();
//         when(element.getReferenceId()).thenReturn(99L);
//         when(referenceTracker.getOrThrow(99L)).thenReturn(refJson);
//         when(refJson.getTarget()).thenReturn(null);
//         resolver.traverseArray(jsonObj);
//         assertNull(target[0]);
//         assertEquals(1, unresolvedRefsSize());
//     }

//     @Test
//     void jsonObjectElementWithoutReferenceIdNonReferenceableClass() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         List<?>[] target = new List<?>[1];
//         JsonObject inner = mock(JsonObject.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { inner });
//         when(jsonObj.getType()).thenReturn(List[].class);
//         doNothing().when(jsonObj).clear();
//         when(inner.getReferenceId()).thenReturn(null);
//         when(inner.isFinished()).thenReturn(false);
//         when(inner.getType()).thenReturn(null);
//         when(readOptions.isNonReferenceableClass(any())).thenReturn(true);
//         doReturn(new ArrayList<>()).when(resolver).createInstance(inner);
//         resolver.traverseArray(jsonObj);
//         assertTrue(target[0] instanceof ArrayList);
//         verify(resolver, never()).push(any(JsonObject.class));
//     }

//     @Test
//     void emptyStringConvertedToNullForNonStringComponent() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Integer[] target = new Integer[1];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { "   " });
//         when(jsonObj.getType()).thenReturn(Integer[].class);
//         doNothing().when(jsonObj).clear();
//         resolver.traverseArray(jsonObj);
//         assertNull(target[0]);
//         verify(resolver).setArrayElement(eq(target), eq(0), isNull());
//     }

//     @Test
//     void defaultHandlingCopiesElementAsIs() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Object[] target = new Object[1];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { 12345 });
//         when(jsonObj.getType()).thenReturn(Object[].class);
//         doNothing().when(jsonObj).clear();
//         resolver.traverseArray(jsonObj);
//         assertEquals(12345, target[0]);
//     }

//     @Test
//     void factoryCreatesSpecialObjectForNonEnumComponent() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Date[] target = new Date[1];
//         Date specialDate = new Date(1630454400000L);
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { "SPECIAL_DATE" });
//         when(jsonObj.getType()).thenReturn(Date[].class);
//         doNothing().when(jsonObj).clear();
//         doReturn(specialDate).when(resolver).readWithFactoryIfExists(eq("SPECIAL_DATE"), any(Type.class));
//         resolver.traverseArray(jsonObj);
//         assertEquals(specialDate, target[0]);
//     }

//     @Test
//     void nestedArrayWithEmptyInnerArray() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         int[][] target = new int[1][];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { new Object[0] });
//         when(jsonObj.getType()).thenReturn(int[][].class);
//         doNothing().when(jsonObj).clear();
//         doReturn(new int[0]).when(resolver).createInstance(any(JsonObject.class));
//         resolver.traverseArray(jsonObj);
//         assertNotNull(target[0]);
//         assertEquals(0, target[0].length);
//     }

//     @Test
//     void jsonObjectElementWithoutReferenceIdAlreadyFinished() throws Exception {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Map<?, ?>[] target = new Map[1];
//         JsonObject inner = mock(JsonObject.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { inner });
//         when(jsonObj.getType()).thenReturn(Map[].class);
//         doNothing().when(jsonObj).clear();
//         when(inner.getReferenceId()).thenReturn(null);
//         when(inner.isFinished()).thenReturn(true);
//         doReturn(new HashMap<>()).when(resolver).createInstance(inner);
//         resolver.traverseArray(jsonObj);
//         assertTrue(target[0] instanceof HashMap);
//         verify(resolver, never()).push(inner);
//     }

//     @Test
//     void emptyStringWhenComponentIsObjectKeepsString() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Object[] target = new Object[1];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { "   " });
//         when(jsonObj.getType()).thenReturn(Object[].class);
//         doNothing().when(jsonObj).clear();
//         resolver.traverseArray(jsonObj);
//         assertEquals("", target[0]);
//     }

//     @Test
//     void nonEmptyStringForStringComponent() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         String[] target = new String[1];
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { "Hello World" });
//         when(jsonObj.getType()).thenReturn(String[].class);
//         doNothing().when(jsonObj).clear();
//         resolver.traverseArray(jsonObj);
//         assertEquals("Hello World", target[0]);
//     }

//     @Test
//     void referenceIdNotPresentThrowsException() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         String[] target = new String[1];
//         JsonObject element = mock(JsonObject.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(target);
//         when(jsonObj.getItems()).thenReturn(new Object[] { element });
//         when(jsonObj.getType()).thenReturn(String[].class);
//         doNothing().when(jsonObj).clear();
//         when(element.getReferenceId()).thenReturn(999L);
//         when(referenceTracker.getOrThrow(999L)).thenThrow(new RuntimeException("Missing reference"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseArray(jsonObj));
//         assertEquals("Missing reference", ex.getMessage());
//     }

//     @Test
//     void nullTargetArrayCausesNullPointerException() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         doNothing().when(jsonObj).setFinished();
//         when(jsonObj.size()).thenReturn(1);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getItems()).thenReturn(new Object[] { 123 });
//         when(jsonObj.getType()).thenReturn(Object[].class);
//         doNothing().when(jsonObj).clear();
//         assertThrows(NullPointerException.class, () -> resolver.traverseArray(jsonObj));
//     }
}