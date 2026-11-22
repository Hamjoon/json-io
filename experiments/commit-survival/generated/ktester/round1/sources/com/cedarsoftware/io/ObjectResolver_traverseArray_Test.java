import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.JsonObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_traverseArray_Test {

    /**
     * Common test fixtures.
     */
    @Mock
    ReadOptions readOptions;

    @Mock
    ReferenceTracker referenceTracker;

    @Mock
    Converter converter;

    TestResolver resolver;

    class MyPojo {
    }

    class MyPojo {
    }

    class MyPojo {
    }

    static class TestResolver extends ObjectResolver {

        final Map<Long, JsonObject> referenceMap = new HashMap<>();

        final Deque<JsonObject> pushed = new ArrayDeque<>();

        TestResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }

        void invokeTraverseArray(JsonObject jsonObj) {
            super.traverseArray(jsonObj);
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> inferredType) {
            return null;
        }

        @Override
        protected Object createInstance(JsonObject jsonObj) {
            return new Object[0];
        }

        @Override
        protected void push(JsonObject jsonObj) {
            pushed.add(jsonObj);
        }

//         @Override
//         protected ReferenceTracker getReferences() {
//             ReferenceTracker mockRefs = mock(ReferenceTracker.class);
//             ???;
//             return mockRefs;
//         }

        @Override
        protected ReadOptions getReadOptions() {
            ReadOptions mockOpts = mock(ReadOptions.class);
            when(mockOpts.isNonReferenceableClass(any())).thenReturn(false);
            return mockOpts;
        }

        public Collection<?> getUnresolvedRefs() {
            return super.unresolvedRefs;
        }
    }

    class MyPojo {
    }

    class MyPojo {
    }

    class MyPojo {
    }

    /* -------------------------------------------------------------
    Helper class used in a few tests.
    -------------------------------------------------------------
     */
    @BeforeEach
    void setupBeforeEach() {
        resolver = new TestResolver(readOptions, referenceTracker, converter);
    }

    /**
     * Helper that runs the nested‑array test for both empty and non‑empty inner arrays.
     */
    private void spyAndVerifyNestedArray(Object[][] target, Object[] inner, JsonObject jsonObj) {
        TestResolver spy = Mockito.spy(resolver);
        doReturn(new Object[0]).when(spy).createInstance(any());
        spy.invokeTraverseArray(jsonObj);
        assertEquals(1, spy.pushed.size(), "push() should be called once for the nested array");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Helper to set a field via reflection (used for isFinished flag)
    -------------------------------------------------------------
     */
    private static void setField(Object obj, String fieldName, Object value) {
        try {
            Field f = obj.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(obj, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------------------
    1. Empty array – method should return without touching the JsonObject.
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_EmptyArray_NoAction() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(0);
        resolver.invokeTraverseArray(jsonObj);
        verify(jsonObj, never()).clear();
    }

    /* -------------------------------------------------------------
    2. Null element – array slot should become null.
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_NullElement_SetsNull() {
        String[] target = new String[1];
        Object[] items = new Object[] { null };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertNull(target[0], "Null element should be stored as null");
        verify(jsonObj).clear();
    }

    @Test
    void traverseArray_EnumFromFactory_ConvertsToEnum() {
        SampleEnum[] target = new SampleEnum[1];
        Object[] items = new Object[] { "GREEN" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        TestResolver spy = Mockito.spy(resolver);
        doReturn("GREEN").when(spy).readWithFactoryIfExists(any(), eq(SampleEnum.class));
        spy.invokeTraverseArray(jsonObj);
        assertEquals(SampleEnum.GREEN, target[0], "String should be converted to enum constant");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    4. Char[] special case – a nested JSON array containing a single
    string is turned into a char[].
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_CharArrayFromString_ProducesCharArray() {
        char[][] target = new char[1][];
        Object[] inner = new Object[] { "abc" };
        Object[] items = new Object[] { inner };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, target[0], "String should be converted to a char[]");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    5. Reference handling – element is a JsonObject with a @ref that
    resolves to an existing target.
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_ReferenceElement_ResolvesReference() {
        Object[] target = new Object[1];
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(42L);
        Object referenced = new Object();
        JsonObject referencedJson = mock(JsonObject.class);
        when(referencedJson.getTarget()).thenReturn(referenced);
        resolver.referenceMap.put(42L, referencedJson);
        Object[] items = new Object[] { element };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertSame(referenced, target[0], "Array element should be set to the referenced target");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    6. Empty string for non‑String component – should become null.
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_EmptyStringNonStringComponent_SetsNull() {
        Integer[] target = new Integer[1];
        Object[] items = new Object[] { "" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertNull(target[0], "Empty string for non‑String component should be stored as null");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    7. Default path – plain value is assigned directly.
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_DefaultAssignment_StoresValue() {
        String[] target = new String[1];
        Object[] items = new Object[] { "hello" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertEquals("hello", target[0]);
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Factory conversion – non‑enum component type (LocalDate)
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_FactoryCreatesNonEnum() {
        LocalDate[] target = new LocalDate[1];
        Object[] items = new Object[] { "2023-01-01" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        TestResolver spy = Mockito.spy(resolver);
        doReturn(LocalDate.of(2023, 1, 1)).when(spy).readWithFactoryIfExists(any(), eq(LocalDate.class));
        spy.invokeTraverseArray(jsonObj);
        assertEquals(LocalDate.of(2023, 1, 1), target[0]);
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Factory conversion – enum component type with String result
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_FactoryReturnsStringForEnum_Converts() {
        DayOfWeek[] target = new DayOfWeek[1];
        Object[] items = new Object[] { "MONDAY" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        TestResolver spy = Mockito.spy(resolver);
        doReturn("MONDAY").when(spy).readWithFactoryIfExists(any(), eq(DayOfWeek.class));
        spy.invokeTraverseArray(jsonObj);
        assertEquals(DayOfWeek.MONDAY, target[0]);
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Factory conversion – enum component type, factory returns enum directly
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_FactoryReturnsEnumDirectly() {
        DayOfWeek[] target = new DayOfWeek[1];
        Object[] items = new Object[] { "MONDAY" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        TestResolver spy = Mockito.spy(resolver);
        doReturn(DayOfWeek.TUESDAY).when(spy).readWithFactoryIfExists(any(), eq(DayOfWeek.class));
        spy.invokeTraverseArray(jsonObj);
        assertEquals(DayOfWeek.TUESDAY, target[0]);
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Enum conversion – invalid constant throws IllegalArgumentException
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_InvalidEnumConstant_Throws() {
        DayOfWeek[] target = new DayOfWeek[1];
        Object[] items = new Object[] { "FUNDAY" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        TestResolver spy = Mockito.spy(resolver);
        doReturn("FUNDAY").when(spy).readWithFactoryIfExists(any(), eq(DayOfWeek.class));
        assertThrows(IllegalArgumentException.class, () -> spy.invokeTraverseArray(jsonObj));
    }

    /* -------------------------------------------------------------
    Factory conversion – incompatible type causes IllegalArgumentException
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_FactoryReturnsIncompatibleType_Throws() {
        String[] target = new String[1];
        Object[] items = new Object[] { "ignored" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        TestResolver spy = Mockito.spy(resolver);
        doReturn(123).when(spy).readWithFactoryIfExists(any(), eq(String.class));
        assertThrows(IllegalArgumentException.class, () -> spy.invokeTraverseArray(jsonObj));
    }

    /* -------------------------------------------------------------
    Nested array – non‑char component type (int[])
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_NestedIntArray_CreatesAndPushes() {
        int[][] target = new int[1][];
        Object[] inner = new Object[] { 1, 2, 3 };
        Object[] items = new Object[] { inner };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        TestResolver spy = Mockito.spy(resolver);
        doReturn(new int[0]).when(spy).createInstance(any());
        spy.invokeTraverseArray(jsonObj);
        assertTrue(target[0] instanceof int[]);
        assertEquals(1, spy.pushed.size(), "push() should be called once for the nested array");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Nested array – String[] empty inner array
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_NestedStringArray_EmptyInner() {
        String[][] target = new String[1][];
        Object[] inner = new Object[0];
        Object[] items = new Object[] { inner };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        spyAndVerifyNestedArray(target, inner, jsonObj);
    }

    /* -------------------------------------------------------------
    Nested array – String[] non‑empty inner array
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_NestedStringArray_NonEmptyInner() {
        String[][] target = new String[1][];
        Object[] inner = new Object[] { "alpha", "beta" };
        Object[] items = new Object[] { inner };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        spyAndVerifyNestedArray(target, inner, jsonObj);
    }

    /* -------------------------------------------------------------
    JsonObject element – reference id present, forward reference
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_ReferenceForward_AddsUnresolvedReference() {
        Object[] target = new Object[1];
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(99L);
        JsonObject forwardJson = mock(JsonObject.class);
        when(forwardJson.getTarget()).thenReturn(null);
        resolver.referenceMap.put(99L, forwardJson);
        Object[] items = new Object[] { element };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertNull(target[0], "Forward reference leaves array slot null");
        assertEquals(1, resolver.getUnresolvedRefs().size(), "One unresolved reference should be recorded");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    JsonObject element – no reference, non‑referenceable class, not finished
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_NonReferenceableClass_NoPush() {
        class MyPojo {
        }
        MyPojo[] target = new MyPojo[1];
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(null);
        setField(element, "isFinished", false);
        ReadOptions mockOpts = mock(ReadOptions.class);
        when(mockOpts.isNonReferenceableClass(eq(MyPojo.class))).thenReturn(true);
        resolver = new TestResolver(mockOpts, referenceTracker, converter);
        Object[] items = new Object[] { element };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertTrue(resolver.pushed.isEmpty(), "push() must NOT be called for non‑referenceable class");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    JsonObject element – no reference, referenceable class, not finished
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_ReferenceableClass_Pushes() {
        class MyPojo {
        }
        MyPojo[] target = new MyPojo[1];
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(null);
        setField(element, "isFinished", false);
        Object[] items = new Object[] { element };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertEquals(1, resolver.pushed.size(), "push() should be called for referenceable, unfinished element");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    JsonObject element – no reference, already finished
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_ElementFinished_NoPush() {
        class MyPojo {
        }
        MyPojo[] target = new MyPojo[1];
        JsonObject element = mock(JsonObject.class);
        when(element.getReferenceId()).thenReturn(null);
        setField(element, "isFinished", true);
        Object[] items = new Object[] { element };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertTrue(resolver.pushed.isEmpty(), "push() must NOT be called for finished element");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Empty string handling for String component type
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_EmptyString_StringComponent_Kept() {
        String[] target = new String[1];
        Object[] items = new Object[] { "" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertEquals("", target[0], "Empty string should be stored when component type is String");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Empty string handling for Object component type
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_EmptyString_ObjectComponent_Kept() {
        Object[] target = new Object[1];
        Object[] items = new Object[] { "   " };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertEquals("   ", target[0], "Blank string should be stored when component type is Object");
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Direct assignment – primitive wrapper element
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_PrimitiveWrapper_DirectAssignment() {
        Integer[] target = new Integer[1];
        Object[] items = new Object[] { 42 };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        resolver.invokeTraverseArray(jsonObj);
        assertEquals(Integer.valueOf(42), target[0]);
        verify(jsonObj).clear();
    }

    /* -------------------------------------------------------------
    Null target array causes NullPointerException
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_NullTarget_ThrowsNPE() {
        Object[] items = new Object[] { "value" };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getJsonArray()).thenReturn(items);
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseArray(jsonObj));
    }

    /* -------------------------------------------------------------
    Null jsonArray causes NullPointerException
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_NullJsonArray_ThrowsNPE() {
        String[] target = new String[1];
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.invokeTraverseArray(jsonObj));
    }

    /* -------------------------------------------------------------
    Primitive array element causes ClassCastException when casting to Object[]
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_PrimitiveArrayElement_CastFails() {
        Object[] target = new Object[1];
        int[] primitiveArray = new int[] { 1, 2, 3 };
        Object[] items = new Object[] { primitiveArray };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        assertThrows(ClassCastException.class, () -> resolver.invokeTraverseArray(jsonObj));
    }

    /* -------------------------------------------------------------
    Char[] component with non‑String inner element causes ClassCastException
    -------------------------------------------------------------
     */
    @Test
    void traverseArray_CharArray_NonStringInner_Throws() {
        char[][] target = new char[1][];
        Object[] inner = new Object[] { Integer.valueOf(5) };
        Object[] items = new Object[] { inner };
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getLength()).thenReturn(1);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.getJsonArray()).thenReturn(items);
        assertThrows(ClassCastException.class, () -> resolver.invokeTraverseArray(jsonObj));
    }
}