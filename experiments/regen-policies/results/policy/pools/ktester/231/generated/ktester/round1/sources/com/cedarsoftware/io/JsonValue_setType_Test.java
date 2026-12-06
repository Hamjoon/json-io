package com.cedarsoftware.io;

import com.cedarsoftware.util.TypeUtilities;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_setType_Test {

    /**
     * Simple concrete implementation of the abstract JsonValue for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Helper generic class used to obtain a TypeVariable for tests.
     */
    private static class Generic<T> {
    }

    /**
     * Helper class whose generic superclass is a resolved ParameterizedType (ArrayList<String>).
     */
    private static class ResolvedStringList extends ArrayList<String> {
    }

    /**
     * Helper class whose generic superclass is an unresolved ParameterizedType (ArrayList<T>).
     */
    private static class UnresolvedStringList<T> extends ArrayList<T> {
    }

    /**
     * Helper class containing a field with a WildcardType (? extends T).
     */
    private static class WildcardHolder<T> {

        List<? extends T> list;
    }

    /**
     * Helper class containing a field with a GenericArrayType (T[]).
     */
    private static class GenericArrayHolder<T> {

        T[] array;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the static cache is cleared before each test to avoid cross‑test interference.
        // The cache is private, but we can reset it indirectly by using reflection.
        try {
            var field = JsonValue.class.getDeclaredField("typeResolvedCache");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            var cache = (java.util.Map<Type, Boolean>) field.get(null);
            cache.clear();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> earlyReturnProvider() {
        // null -> no change
        // same instance (String.class) -> no change
        // equal but different instance (new Type that equals String.class) -> no change
        // Object.class when current type is non‑null -> no change
        Type equalString = new Type() {

            @Override
            public String getTypeName() {
                return String.class.getTypeName();
            }

            @Override
            public String toString() {
                return String.class.getName();
            }

            @Override
            public boolean equals(Object o) {
                return o == String.class || (o instanceof Type && ((Type) o).getTypeName().equals(getTypeName()));
            }

            @Override
            public int hashCode() {
                return getTypeName().hashCode();
            }
        };
        return Stream.of(Arguments.of(null, String.class), Arguments.of(String.class, String.class), Arguments.of(equalString, String.class), Arguments.of(Object.class, String.class));
    }

    @Test
    void setType_NullOrSame_NoChange() {
        TestJsonValue jv = new TestJsonValue();
        // first set to a concrete type
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());
        // setting the same type again must be a no‑op
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());
        // setting null must also be a no‑op
        jv.setType(null);
        assertEquals(String.class, jv.getType());
    }

    @Test
    void setType_ObjectClassWhenAlreadySet_NoChange() {
        TestJsonValue jv = new TestJsonValue();
        jv.setType(Integer.class);
        assertEquals(Integer.class, jv.getType());
        // Object.class is ignored when a more specific type is already present
        jv.setType(Object.class);
        assertEquals(Integer.class, jv.getType());
    }

    @Test
    void setType_Unresolved_ThrowsException() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            mocked.when(() -> TypeUtilities.hasUnresolvedType(any())).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            Type unresolved = mock(Type.class);
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(unresolved));
            assertTrue(ex.getMessage().contains("Unresolved type"));
        }
    }

    @Test
    void setType_Resolved_SetsAndCaches() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            // First call: the type is not cached, so hasUnresolvedType is consulted.
            mocked.when(() -> TypeUtilities.hasUnresolvedType(any())).thenReturn(false);
            TestJsonValue jv = new TestJsonValue();
            Type type = String.class;
            jv.setType(type);
            assertEquals(type, jv.getType());
            // Verify that the static utility was called exactly once for this type.
            mocked.verify(() -> TypeUtilities.hasUnresolvedType(type), times(1));
            // Reset interactions to verify caching on the second call.
            mocked.reset();
            // Second call with the same type should hit the cache and not call the utility.
            jv.setType(type);
            assertEquals(type, jv.getType());
            // No further interactions means the cache worked.
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void setType_ObjectWhenCurrentNull_IsAccepted() {
        TestJsonValue jv = new TestJsonValue();
        // No prior type, Object.class should be set.
        jv.setType(Object.class);
        assertEquals(Object.class, jv.getType());
    }

    @Test
    void setType_ResolvedParameterizedType_IsAccepted() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            mocked.when(() -> TypeUtilities.hasUnresolvedType(any())).thenReturn(false);
            TestJsonValue jv = new TestJsonValue();
            // Resolved ParameterizedType: ArrayList<String>
            Type paramType = ResolvedStringList.class.getGenericSuperclass();
            jv.setType(paramType);
            assertEquals(paramType, jv.getType());
            // Verify only one call to hasUnresolvedType for this type.
            mocked.verify(() -> TypeUtilities.hasUnresolvedType(paramType), times(1));
        }
    }

    @Test
    void setType_UnresolvedTypeVariable_ThrowsException() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            TypeVariable<?> tv = Generic.class.getTypeParameters()[0];
            mocked.when(() -> TypeUtilities.hasUnresolvedType(tv)).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(tv));
            assertTrue(ex.getMessage().contains("Unresolved type"));
        }
    }

    @Test
    void setType_UnresolvedTypeVariable_CacheHit_NoReevaluation() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            TypeVariable<?> tv = Generic.class.getTypeParameters()[0];
            mocked.when(() -> TypeUtilities.hasUnresolvedType(tv)).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            // First call throws and caches false.
            assertThrows(JsonIoException.class, () -> jv.setType(tv));
            // Reset mock interactions to ensure no further calls.
            mocked.reset();
            // Second call should hit cache and throw again without invoking hasUnresolvedType.
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(tv));
            assertTrue(ex.getMessage().contains("Unresolved type"));
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void setType_UnresolvedParameterizedType_ThrowsException() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            // ParameterizedType with unresolved type argument (ArrayList<T>)
            Type unresolvedParam = UnresolvedStringList.class.getGenericSuperclass();
            mocked.when(() -> TypeUtilities.hasUnresolvedType(unresolvedParam)).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(unresolvedParam));
            assertTrue(ex.getMessage().contains("Unresolved type"));
        }
    }

    @Test
    void setType_UnresolvedParameterizedType_CacheHit_NoReevaluation() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            Type unresolvedParam = UnresolvedStringList.class.getGenericSuperclass();
            mocked.when(() -> TypeUtilities.hasUnresolvedType(unresolvedParam)).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            // First call caches false.
            assertThrows(JsonIoException.class, () -> jv.setType(unresolvedParam));
            mocked.reset();
            // Second call should hit cache.
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(unresolvedParam));
            assertTrue(ex.getMessage().contains("Unresolved type"));
            mocked.verifyNoInteractions();
        }
    }

    @Test
    void setType_UnresolvedWildcardType_ThrowsException() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            // Obtain WildcardType ? extends T from field generic type.
            Field f = WildcardHolder.class.getDeclaredField("list");
            ParameterizedType pt = (ParameterizedType) f.getGenericType();
            WildcardType wt = (WildcardType) pt.getActualTypeArguments()[0];
            mocked.when(() -> TypeUtilities.hasUnresolvedType(wt)).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(wt));
            assertTrue(ex.getMessage().contains("Unresolved type"));
        } catch (NoSuchFieldException e) {
            fail("Reflection failed while obtaining WildcardType", e);
        }
    }

    @Test
    void setType_UnresolvedWildcardType_CacheHit_NoReevaluation() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            Field f = WildcardHolder.class.getDeclaredField("list");
            ParameterizedType pt = (ParameterizedType) f.getGenericType();
            WildcardType wt = (WildcardType) pt.getActualTypeArguments()[0];
            mocked.when(() -> TypeUtilities.hasUnresolvedType(wt)).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            // First call caches false.
            assertThrows(JsonIoException.class, () -> jv.setType(wt));
            mocked.reset();
            // Second call should hit cache.
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(wt));
            assertTrue(ex.getMessage().contains("Unresolved type"));
            mocked.verifyNoInteractions();
        } catch (NoSuchFieldException e) {
            fail("Reflection failed while obtaining WildcardType", e);
        }
    }

    @Test
    void setType_UnresolvedGenericArrayType_ThrowsException() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            // Obtain GenericArrayType T[] from field generic type.
            Field f = GenericArrayHolder.class.getDeclaredField("array");
            GenericArrayType gat = (GenericArrayType) f.getGenericType();
            mocked.when(() -> TypeUtilities.hasUnresolvedType(gat)).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(gat));
            assertTrue(ex.getMessage().contains("Unresolved type"));
        } catch (NoSuchFieldException e) {
            fail("Reflection failed while obtaining GenericArrayType", e);
        }
    }

    @Test
    void setType_UnresolvedGenericArrayType_CacheHit_NoReevaluation() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            Field f = GenericArrayHolder.class.getDeclaredField("array");
            GenericArrayType gat = (GenericArrayType) f.getGenericType();
            mocked.when(() -> TypeUtilities.hasUnresolvedType(gat)).thenReturn(true);
            TestJsonValue jv = new TestJsonValue();
            // First call caches false.
            assertThrows(JsonIoException.class, () -> jv.setType(gat));
            mocked.reset();
            // Second call should hit cache.
            JsonIoException ex = assertThrows(JsonIoException.class, () -> jv.setType(gat));
            assertTrue(ex.getMessage().contains("Unresolved type"));
            mocked.verifyNoInteractions();
        } catch (NoSuchFieldException e) {
            fail("Reflection failed while obtaining GenericArrayType", e);
        }
    }

    @Test
    void cacheReuse_ResolvedDifferentTypes_UpdatesSuccessfully() {
        try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
            mocked.when(() -> TypeUtilities.hasUnresolvedType(any())).thenReturn(false);
            TestJsonValue jv = new TestJsonValue();
            // First type: Long
            jv.setType(Long.class);
            assertEquals(Long.class, jv.getType());
            // Second type: Byte (different but also resolved)
            jv.setType(Byte.class);
            assertEquals(Byte.class, jv.getType());
            // Verify that hasUnresolvedType was called for each distinct type exactly once.
            mocked.verify(() -> TypeUtilities.hasUnresolvedType(Long.class), times(1));
            mocked.verify(() -> TypeUtilities.hasUnresolvedType(Byte.class), times(1));
        }
    }

    @ParameterizedTest(name = "{index} => type={0}, expectedType={1}")
    @MethodSource("earlyReturnProvider")
    void setType_EarlyReturnScenarios(Type inputType, Type expectedResult) {
        TestJsonValue jv = new TestJsonValue();
        // prime with a non‑null type to test equals/instance guard
        jv.setType(String.class);
        assertEquals(String.class, jv.getType());
        // invoke setType with the test input
        jv.setType(inputType);
        // verify the internal type remains as expected
        assertEquals(expectedResult, jv.getType());
    }
}
