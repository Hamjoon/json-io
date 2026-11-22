import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.TypeUtilities;
import com.cedarsoftware.io.JsonIoException;

@ExtendWith(MockitoExtension.class)
class JsonValue_setType_Test {

    /**
     * Holds the instance under test.
     */
    private TestJsonValue jsonValue;

    /**
     * Holds a reference to the private static cache so we can clear it between tests.
     */
    private static Map<Type, Boolean> typeResolvedCache;

    /**
     * Simple concrete implementation of the abstract {@link JsonValue} for testing purposes.
     */
//     private static class TestJsonValue extends JsonValue {

//         @Override
//         public boolean isArray() {
//             return false;
//         }

        // JsonValue has several other abstract “type‑checking” methods.  For the
        // purposes of these tests they can all safely return false.
//         @Override
//         public boolean isObject() {
//             return false;
//         }

//         @Override
//         public boolean isString() {
//             return false;
//         }

//         @Override
//         public boolean isNumber() {
//             return false;
//         }

//         @Override
//         public boolean isBoolean() {
//             return false;
//         }

//         @Override
//         public boolean isNull() {
//             return false;
//         }
    }

    /**
     * Helper class used in a few tests to expose generic field types.
     */
    private static class Dummy {

        List<String> list;

        Map<String, Integer> map;
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static cache via reflection once.
//         var field = JsonValue.class.getDeclaredField("typeResolvedCache");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Type, Boolean> cache = (Map<Type, Boolean>) field.get(null);
        typeResolvedCache = cache;
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache does not retain state that could affect other tests.
        typeResolvedCache.clear();
    }

//     @Test
//     void setType_nullOrSameReferenceDoesNothing() {
//         // Arrange – set an initial type.
//         jsonValue.setType(String.class);
//         assertEquals(String.class, jsonValue.getType());
//         // Act – pass null – should be ignored.
//         jsonValue.setType(null);
//         assertEquals(String.class, jsonValue.getType(), "Null should not change the stored type");
//         // Act – pass the same reference again – should be ignored.
//         jsonValue.setType(String.class);
//         assertEquals(String.class, jsonValue.getType(), "Same reference should not change the stored type");
//     }

//     @Test
//     void setType_sameValueEqualsDoesNothing() {
//         // Arrange – set an initial type.
//         jsonValue.setType(Integer.class);
//         assertEquals(Integer.class, jsonValue.getType());
//         // Act – pass a different instance that is equal (Class.equals works by reference,
//         // but we also test the equals path)
//         Type equalType = Integer.class;
//         jsonValue.setType(equalType);
//         assertEquals(Integer.class, jsonValue.getType(), "Equal value should not change the stored type");
//     }

//     @Test
//     void setType_objectClassWhenAlreadySetDoesNothing() {
//         // Arrange – set a concrete type first.
//         jsonValue.setType(Double.class);
//         assertEquals(Double.class, jsonValue.getType());
//         // Act – try to downgrade to Object.class – should be ignored.
//         jsonValue.setType(Object.class);
//         assertEquals(Double.class, jsonValue.getType(), "Object.class should not replace an existing concrete type");
//     }

//     @Test
//     void setType_unresolvedTypeThrowsException() {
//         // Arrange – create a mock Type that will be reported as unresolved.
//         Type mockUnresolved = mock(Type.class);
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(mockUnresolved)).thenReturn(true);
//             // Act & Assert – JsonIoException must be thrown.
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonValue.setType(mockUnresolved), "Unresolved types must cause JsonIoException");
//             assertTrue(ex.getMessage().contains("Unresolved type"));
//         }
//     }

//     @Test
//     void setType_resolvedTypeIsStored() {
//         // Arrange – a type that is resolved.
//         Type resolved = String.class;
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(resolved)).thenReturn(false);
//             // Act – set the type.
//             jsonValue.setType(resolved);
//         }
//         // Assert – the type field was updated.
//         assertEquals(resolved, jsonValue.getType(), "Resolved type should be stored in the JsonValue");
//     }

//     @Test
//     void setType_cachedResolutionIsReused() {
//         // First call – resolve and cache the result.
//         Type typeA = Integer.class;
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(typeA)).thenReturn(false);
//             jsonValue.setType(typeA);
//         }
//         assertEquals(Integer.class, jsonValue.getType());
//         // Reset the instance to a fresh one to test cache reuse.
//         jsonValue = new TestJsonValue();
//         // Second call – the cache already contains the resolution, so the static method should not be invoked.
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             jsonValue.setType(typeA);
//             mocked.verifyNoInteractions();
//         }
//         assertEquals(Integer.class, jsonValue.getType(), "Cached resolution should allow setting the type without calling hasUnresolvedType again");
//     }

//     @Test
//     void setType_objectClassWhenNoPriorTypeIsAccepted() {
//         // No prior type (type == null)
//         jsonValue.setType(Object.class);
//         assertEquals(Object.class, jsonValue.getType(), "Object.class should be stored when no type is present");
//     }

//     @Test
//     void setType_primitiveTypesAreStored() {
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(int.class)).thenReturn(false);
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(boolean.class)).thenReturn(false);
//             jsonValue.setType(int.class);
//             jsonValue.setType(boolean.class);
//         }
//         assertEquals(boolean.class, jsonValue.getType(), "Last primitive type should be stored");
//     }

//     @Test
//     void setType_arrayTypesAreStored() {
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(String[].class)).thenReturn(false);
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(int[].class)).thenReturn(false);
//             jsonValue.setType(String[].class);
//             assertEquals(String[].class, jsonValue.getType());
//             jsonValue.setType(int[].class);
//             assertEquals(int[].class, jsonValue.getType());
//         }
//     }

//     @Test
//     void setType_parameterizedResolvedTypesAreStored() throws NoSuchFieldException {
//         Type listType = Dummy.class.getDeclaredField("list").getGenericType();
//         Type mapType = Dummy.class.getDeclaredField("map").getGenericType();
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(listType)).thenReturn(false);
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(mapType)).thenReturn(false);
//             jsonValue.setType(listType);
//             assertEquals(listType, jsonValue.getType(), "Parameterized List<String> should be stored");
//             jsonValue.setType(mapType);
//             assertEquals(mapType, jsonValue.getType(), "Parameterized Map<String,Integer> should be stored");
//         }
//     }

//     @Test
//     void setType_unresolvedTypeVariableThrowsException() {
//         Type mockVar = mock(TypeVariable.class);
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(mockVar)).thenReturn(true);
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonValue.setType(mockVar), "Unresolved TypeVariable must cause JsonIoException");
//             assertTrue(ex.getMessage().contains("Unresolved type"));
//         }
//     }

//     @Test
//     void setType_unresolvedWildcardThrowsException() {
//         Type mockWildcard = mock(WildcardType.class);
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(mockWildcard)).thenReturn(true);
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonValue.setType(mockWildcard));
//             assertTrue(ex.getMessage().contains("Unresolved type"));
//         }
//     }

//     @Test
//     void setType_unresolvedGenericArrayThrowsException() {
//         // GenericArrayType whose component type is a TypeVariable (unresolved)
//         TypeVariable<?> mockVar = mock(TypeVariable.class);
//         GenericArrayType mockArray = mock(GenericArrayType.class);
//         when(mockArray.getGenericComponentType()).thenReturn(mockVar);
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(mockArray)).thenReturn(true);
//             JsonIoException ex = assertThrows(JsonIoException.class, () -> jsonValue.setType(mockArray));
//             assertTrue(ex.getMessage().contains("Unresolved type"));
//         }
//     }

//     @Test
//     void setType_cachedResolutionIsReusedForResolvedType() {
//         Type type = Integer.class;
//         // First call – resolve and cache
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(type)).thenReturn(false);
//             jsonValue.setType(type);
//             mocked.verify(() -> TypeUtilities.hasUnresolvedType(type), times(1));
//         }
//         assertTrue(typeResolvedCache.get(type), "Cache should contain true for resolved type");
//         // Second instance – cache hit, static method must NOT be invoked
//         jsonValue = new TestJsonValue();
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             jsonValue.setType(type);
//             mocked.verifyNoInteractions();
//         }
//         assertEquals(Integer.class, jsonValue.getType());
//     }

//     @Test
//     void setType_cachedResolutionIsReusedForUnresolvedType() {
//         Type mockVar = mock(TypeVariable.class);
//         // First call – unresolved, cache stores false and exception is thrown
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(mockVar)).thenReturn(true);
//             assertThrows(JsonIoException.class, () -> jsonValue.setType(mockVar));
//             mocked.verify(() -> TypeUtilities.hasUnresolvedType(mockVar), times(1));
//         }
//         assertFalse(typeResolvedCache.get(mockVar), "Cache should contain false for unresolved type");
//         // Second call – should hit cache and throw without invoking hasUnresolvedType again
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             assertThrows(JsonIoException.class, () -> jsonValue.setType(mockVar));
//             mocked.verifyNoInteractions();
//         }
//     }

//     @Test
//     void setType_cacheEntryCreatedForFirstUnresolvedCall() {
//         Type mockVar = mock(TypeVariable.class);
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(mockVar)).thenReturn(true);
//             assertThrows(JsonIoException.class, () -> jsonValue.setType(mockVar));
//         }
//         assertTrue(typeResolvedCache.containsKey(mockVar), "Cache must contain an entry after first unresolved call");
//         assertEquals(Boolean.FALSE, typeResolvedCache.get(mockVar));
//     }

//     @Test
//     void setType_cacheEntryCreatedForFirstResolvedCall() {
//         Type type = Double.class;
//         try (MockedStatic<TypeUtilities> mocked = mockStatic(TypeUtilities.class)) {
//             mocked.when(() -> TypeUtilities.hasUnresolvedType(type)).thenReturn(false);
//             jsonValue.setType(type);
//         }
//         assertTrue(typeResolvedCache.containsKey(type), "Cache must contain an entry after first resolved call");
//         assertEquals(Boolean.TRUE, typeResolvedCache.get(type));
//     }
}