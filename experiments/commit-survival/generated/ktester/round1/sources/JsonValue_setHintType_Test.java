package com.cedarsoftware.io;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JsonValue_setHintType_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass of {@link JsonValue} used for testing.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    private static final class ArgumentsHolder {

        final Class<?> type;

        final String description;

        ArgumentsHolder(Class<?> type, String description) {
            this.type = type;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        jsonValue = null;
    }

    private static Stream<ArgumentsHolder> edgeCaseProvider() {
        return Stream.of(new ArgumentsHolder(int.class, "primitive int"), new ArgumentsHolder(String[].class, "array of String"), new ArgumentsHolder(Collection.class, "interface Collection"), new ArgumentsHolder(String.class, "same value as existing"));
    }

    /**
     * Helper that uses reflection to set a protected {@code int} field on {@link JsonValue}.
     *
     * @param instance  the JsonValue instance
     * @param fieldName the name of the field to set
     * @param value     the int value to assign
     */
    private static void setProtectedIntField(JsonValue instance, String fieldName, int value) throws Exception {
        Field f = JsonValue.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setInt(instance, value);
    }

//     @Test
//     void setHintType_assignsNonNullClass() {
//         Class<?> expected = String.class;
//         jsonValue.setHintType(expected);
//         assertSame(expected, jsonValue.getHintType(), "setHintType should store the exact Class instance that was passed");
//     }

//     @Test
//     void setHintType_assignsNull() {
//         jsonValue.setHintType(Integer.class);
//         jsonValue.setHintType(null);
//         assertNull(jsonValue.getHintType(), "setHintType should allow the hint type to be cleared by passing null");
//     }

//     @Test
//     void setHintType_doesNotAffectOtherFields() {
//         jsonValue.setJavaType(Double.class);
//         jsonValue.setTarget(new Object());
//         jsonValue.setId(123L);
//         jsonValue.setReferenceId(456L);
//         jsonValue.setHintType(Long.class);
//         jsonValue.setHintType(Boolean.class);
//         assertEquals(Double.class, jsonValue.getJavaType(), "setHintType must not modify javaType");
//         assertNotNull(jsonValue.getTarget(), "setHintType must not modify target");
//         assertEquals(123L, jsonValue.getId(), "setHintType must not modify id");
//         assertEquals(456L, jsonValue.getReferenceId(), "setHintType must not modify reference id");
//         assertSame(Boolean.class, jsonValue.getHintType(), "hintType should be updated to the new class");
//     }

//     @Test
//     void setHintType_assignsNull_clearsPreviousHint() {
//         jsonValue.setHintType(Integer.class);
//         assertNotNull(jsonValue.getHintType(), "pre‑condition failed: hintType should be non‑null");
//         jsonValue.setHintType(null);
//         assertNull(jsonValue.getHintType(), "setHintType should allow the hint type to be cleared by passing null");
//     }

//     @Test
//     void setHintType_overwritesExistingHint() {
//         jsonValue.setHintType(Integer.class);
//         assertSame(Integer.class, jsonValue.getHintType(), "pre‑condition failed: hintType should be Integer.class");
//         jsonValue.setHintType(Double.class);
//         assertSame(Double.class, jsonValue.getHintType(), "setHintType must replace the previous hint with the new class");
//     }

//     @ParameterizedTest(name = "setHintType with {0}")
//     @MethodSource("edgeCaseProvider")
//     void setHintType_edgeCases(ArgumentsHolder holder) {
//         if (holder.type == String.class) {
//             jsonValue.setHintType(String.class);
//         }
//         jsonValue.setHintType(holder.type);
//         assertSame(holder.type, jsonValue.getHintType(), () -> "Expected hintType to be set to " + holder.type);
//     }

//     @Test
//     void setHintType_immutabilityWithPrePopulatedFields() throws Exception {
//         jsonValue.setJavaType(Boolean.class);
//         Object preTarget = new Object();
//         jsonValue.setTarget(preTarget);
//         jsonValue.setId(12345L);
//         jsonValue.setReferenceId(6789L);
//         jsonValue.setFinished();
//         setProtectedIntField(jsonValue, "line", 10);
//         setProtectedIntField(jsonValue, "col", 20);
//         assertEquals(Boolean.class, jsonValue.getJavaType());
//         assertSame(preTarget, jsonValue.getTarget());
//         assertEquals(12345L, jsonValue.getId());
//         assertEquals(6789L, jsonValue.getReferenceId());
//         assertTrue(jsonValue.isFinished());
//         assertEquals(10, jsonValue.getLine());
//         assertEquals(20, jsonValue.getCol());
//         jsonValue.setHintType(Double.class);
//         assertSame(Double.class, jsonValue.getHintType(), "hintType must be updated to the new class");
//         assertEquals(Boolean.class, jsonValue.getJavaType(), "javaType must remain unchanged");
//         assertSame(preTarget, jsonValue.getTarget(), "target must remain unchanged");
//         assertTrue(jsonValue.isFinished(), "isFinished must remain unchanged");
//         assertEquals(12345L, jsonValue.getId(), "id must remain unchanged");
//         assertEquals(6789L, jsonValue.getReferenceId(), "refId must remain unchanged");
//         assertEquals(10, jsonValue.getLine(), "line must remain unchanged");
//         assertEquals(20, jsonValue.getCol(), "col must remain unchanged");
//     }
}