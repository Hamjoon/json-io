import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Primitives_isNativeJsonType_Test {

    /**
     * Holds a reference to the private static {@code NATIVE_JSON_TYPES} field.
     */
    private static Field nativeJsonTypesField;

    /**
     * Cached reference to the mutable Set instance stored in the field.
     */
    private static Set<Class<?>> nativeJsonTypesSet;

    class LocalCustomJsonType {
    }

    class LocalCustomPojo {
    }

    /**
     * Dummy user‑defined JSON type used in some tests.
     */
//     class LocalCustomJsonType {
    }

    /**
     * Dummy user‑defined POJO used in some tests.
     */
//     class LocalCustomPojo {
    }

    /**
     * Empty placeholder class.
     */
    class CustomPojo {
    }

    /**
     * Empty placeholder class.
     */
    class CustomJsonType {
    }

//     class LocalCustomJsonType {
    }

//     class LocalCustomPojo {
    }

    /**
     * Initialise reflective access once for the whole test class.
     */
    @BeforeAll
    static void initReflection() throws Exception {
//         nativeJsonTypesField = Primitives.class.getDeclaredField("NATIVE_JSON_TYPES");
        nativeJsonTypesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) nativeJsonTypesField.get(null);
        nativeJsonTypesSet = Objects.requireNonNull(set, "NATIVE_JSON_TYPES set must not be null");
    }

    /**
     * Ensure a clean slate before each test – remove all previously added entries.
     */
    @BeforeEach
    void clearNativeJsonTypes() {
        nativeJsonTypesSet.clear();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(String.class, true, "String added to NATIVE_JSON_TYPES should be recognised as native JSON type", true), Arguments.of(Integer.class, false, "Integer not present in NATIVE_JSON_TYPES should return false", false), Arguments.of(null, false, "null not present in NATIVE_JSON_TYPES should return false", false), Arguments.of(ArrayList.class, false, "ArrayList not explicitly added should return false even if List is registered", false));
    }

    private static Stream<Arguments> dynamicAdditionProvider() {
        // A user‑defined type used in the dynamic‑addition tests.
        class LocalCustomJsonType {
        }
        return Stream.of(Arguments.of(Integer.class, true, "After adding Integer dynamically, isNativeJsonType should return true", Integer.class), Arguments.of(LocalCustomJsonType.class, true, "User‑defined class added dynamically should be recognised", LocalCustomJsonType.class), Arguments.of(null, true, "When null is added to NATIVE_JSON_TYPES, calling with null should return true", null));
    }

    private static Stream<Arguments> edgeTypesProvider() {
        return Stream.of(Arguments.of(int.class, false, "Primitive type int should not be recognised as native JSON type"), Arguments.of(int[].class, false, "Array type int[] should not be recognised as native JSON type"), Arguments.of(HashMap.class, false, "Concrete implementation HashMap should not be recognised unless explicitly added"), Arguments.of(Boolean.class, false, "Boolean not present in NATIVE_JSON_TYPES should return false"));
    }

//     @Test
//     @DisplayName("isNativeJsonType returns false for null argument")
//     void testIsNativeJsonTypeWithNull() {
//         assertFalse(Primitives.isNativeJsonType(null), "Calling isNativeJsonType with null should return false when not registered");
//     }

//     @Test
//     @DisplayName("isNativeJsonType returns false for a primitive wrapper class")
//     void testIsNativeJsonTypeWithPrimitiveWrapper() {
//         assertFalse(Primitives.isNativeJsonType(Integer.class), "Integer.class is not a native JSON type by default");
//         assertFalse(Primitives.isNativeJsonType(Boolean.class), "Boolean.class is not a native JSON type by default");
//     }

//     @Test
//     @DisplayName("isNativeJsonType returns false for a user‑defined class")
//     void testIsNativeJsonTypeWithCustomClass() {
//         class LocalCustomPojo {
//         }
//         assertFalse(Primitives.isNativeJsonType(LocalCustomPojo.class), "A custom class should not be recognised as a native JSON type");
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("basicFunctionalityProvider")
//     void testBasicFunctionality(Class<?> input, boolean expected, String description, boolean addInput) {
//         // Optionally add the *input* class to the set before invoking the method.
//         if (addInput && (input != null)) {
//             nativeJsonTypesSet.add(input);
//         }
//         // Special case: to verify that a subclass is not matched when only its
//         // superclass is registered, we add List.class when the input is ArrayList.
//         if (input == ArrayList.class) {
//             nativeJsonTypesSet.add(List.class);
//         }
//         boolean actual = Primitives.isNativeJsonType(input);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("dynamicAdditionProvider")
//     void testDynamicAddition(Class<?> input, boolean expected, String description, Class<?> toAdd) {
//         // Add the specified class (or null) to the internal set before the call.
//         nativeJsonTypesSet.add(toAdd);
//         boolean actual = Primitives.isNativeJsonType(input);
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("edgeTypesProvider")
//     void testEdgeTypes(Class<?> input, boolean expected, String description) {
//         // No modifications to the set – we rely on the default empty state.
//         boolean actual = Primitives.isNativeJsonType(input);
//         assertEquals(expected, actual, description);
//     }
}