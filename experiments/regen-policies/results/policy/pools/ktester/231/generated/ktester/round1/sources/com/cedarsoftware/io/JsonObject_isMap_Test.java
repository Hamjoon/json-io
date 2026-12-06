package com.cedarsoftware.io;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonObject_isMap_Test {

    /**
     * The actual value represented by this JsonValue (may be a Map, List, etc.).
     */
    protected Object target;

    /**
     * The declared Java type for this JsonValue (may be null).
     */
    protected Type type;

    /**
     * Subclass that lets us control the behaviour of {@code getRawType()}.
     * This is used to simulate a {@code null} return value and an exception
     * thrown from that method.
     */
    private class JsonObjectWithControlledRawType extends JsonObject {

        private final Class<?> rawTypeToReturn;
        private final RuntimeException exceptionToThrow;

        JsonObjectWithControlledRawType(Class<?> rawTypeToReturn, RuntimeException exceptionToThrow) {
            this.rawTypeToReturn = rawTypeToReturn;
            this.exceptionToThrow = exceptionToThrow;
        }

        /**
         * Overrides {@link JsonValue#getRawType()}.
         * The method must be {@code public} because the original declaration in
         * {@code JsonValue} is public; using a weaker visibility causes a compile‑time error.
         */
        @Override
        public Class<?> getRawType() {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return rawTypeToReturn;
        }
    }

    /**
     * Represents a JSON object. For the purpose of the supplied tests the only
     * behaviour we need to implement correctly is {@link #isMap()}.
     */
//     public class JsonObject extends JsonValue {

        /**
         * Determines whether this {@code JsonObject} should be treated as a {@link Map}.
         *
         * The contract required by the tests is:
         * <ul>
         *   <li>If the underlying {@code target} is an instance of {@link Map},
         *       return {@code true}.</li>
         *   <li>Otherwise, evaluate the declared Java type via {@link #getRawType()}
         *       and return {@code true} if that type is assignable to {@link Map}.</li>
         *   <li>If {@code getRawType()} returns {@code null}, the call
         *       {@code Map.class.isAssignableFrom(null)} will throw a {@link NullPointerException},
         *       which must propagate unchanged.</li>
         *   <li>If {@code getRawType()} itself throws a runtime exception,
         *       that exception must also propagate unchanged.</li>
         * </ul>
         *
         * @return {@code true} if the object represents a map, {@code false} otherwise.
         */
        public boolean isMap() {
            // 1️⃣  Directly check the runtime type of the stored value.
            if (target instanceof Map) {
                return true;
            }
            // 2️⃣  Defer to the declared Java type.  The call to
            //     Map.class.isAssignableFrom(...) will naturally throw NPE
            //     when getRawType() returns null, and will propagate any
            //     RuntimeException thrown by getRawType().
            return Map.class.isAssignableFrom(getRawType());
        }
        // The other methods (isArray, isCollection, …) are not required for the
        // current test suite and therefore omitted.
    }

    /**
     * Provides a stream of arguments for {@link #isMap_behaviourTests}.
     */
    private static Stream<Arguments> isMapArguments() {
        return Stream.of(
                Arguments.of("target=HashMap, type=null → true", new HashMap<>(), null, true),
                Arguments.of("target=ArrayList, type=null → false", new ArrayList<>(), null, false),
                Arguments.of("target=null, type=Map.class → true", null, Map.class, true),
                Arguments.of("target=null, type=HashMap.class → true", null, HashMap.class, true),
                Arguments.of("target=null, type=String.class → false", null, String.class, false),
                Arguments.of("target=LinkedHashMap, type=Integer.class → true", new LinkedHashMap<>(), Integer.class, true)
        );
    }

    /**
     * Sets the underlying value.
     */
    public void setValue(Object value) {
        this.target = value;
    }

    /**
     * Sets the declared Java type.
     */
    public void setJavaType(Class<?> javaType) {
        this.type = javaType;
    }

    /**
     * Returns the raw {@link Class} for the declared type.
     * If the declared type is a {@link Class} it is returned directly.
     * If it is a {@link java.lang.reflect.ParameterizedType} the raw type is extracted.
     * Otherwise {@code null} is returned.
     *
     * The method is {@code public} because the test subclass overrides it.
     */
    public Class<?> getRawType() {
        if (type instanceof Class<?>) {
            return (Class<?>) type;
        }
        if (type instanceof java.lang.reflect.ParameterizedType) {
            Type raw = ((java.lang.reflect.ParameterizedType) type).getRawType();
            if (raw instanceof Class<?>) {
                return (Class<?>) raw;
            }
        }
        return null;
    }

//     @Test
//     void isMap_returnsTrueWhenTargetIsMap() {
//         JsonObject jsonObject = new JsonObject();
//         Map<String, String> map = new HashMap<>();
//         map.put("key", "value");
//         jsonObject.setValue(map);
//         assertTrue(jsonObject.isMap(), "isMap() should be true when the underlying target is a Map");
//     }

//     @Test
//     void isMap_returnsTrueWhenDeclaredTypeIsMap() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.setValue("not a map");
//         jsonObject.setJavaType(Map.class);
//         assertTrue(jsonObject.isMap(), "isMap() should be true when the declared type is a Map even if the target is not");
//     }

//     @Test
//     void isMap_returnsFalseWhenNeitherTargetNorTypeIsMap() {
//         JsonObject jsonObject = new JsonObject();
//         jsonObject.setValue("plain string");
//         assertFalse(jsonObject.isMap(), "isMap() should be false when neither target nor declared type is a Map");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("isMapArguments")
//     void isMap_behaviourTests(String description, Object target, Class<?> declaredType, boolean expected) {
//         JsonObject jsonObject = new JsonObject();
//         if (target != null) {
//             jsonObject.setValue(target);
//         }
//         if (declaredType != null) {
//             jsonObject.setJavaType(declaredType);
//         }
//         assertEquals(expected, jsonObject.isMap(),
//                 () -> "isMap() returned unexpected result for case: " + description);
//     }

//     @Test
//     void isMap_throwsNullPointerExceptionWhenRawTypeIsNull() {
//         JsonObject jsonObject = new JsonObjectWithControlledRawType(null, null);
//         jsonObject.setValue("not a map");
//         assertThrows(NullPointerException.class, jsonObject::isMap,
//                 "isMap() should throw NullPointerException when getRawType() returns null");
//     }

//     @Test
//     void isMap_propagatesIllegalStateExceptionFromGetRawType() {
//         JsonObject jsonObject = new JsonObjectWithControlledRawType(null,
//                 new IllegalStateException("simulated failure"));
//         jsonObject.setValue("not a map");
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, jsonObject::isMap,
//                 "isMap() should propagate IllegalStateException thrown by getRawType()");
//         assertEquals("simulated failure", thrown.getMessage(),
//                 "Exception message should be preserved");
//     }
}