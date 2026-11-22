package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonValue_setJavaType_Test {

    private TestJsonValue jsonValue;

    /**
     * Simple concrete subclass used only for testing the protected fields.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
    }

    /**
     * Container for a single parameterized test case.
     */
    private static class SetJavaTypeCase {

        // hintType before calling setJavaType (null = not set)
        final Class<?> preHint;

        // argument passed to setJavaType (null = pass null)
        final Class<?> input;

        // expected value of javaType after call
        final Class<?> expectedJava;

        // expected value of hintType after call
        final Class<?> expectedHint;

        // expected result of getJavaTypeName() (null = not checked)
        final String expectedJavaTypeName;

        SetJavaTypeCase(Class<?> preHint, Class<?> input, Class<?> expectedJava, Class<?> expectedHint, String expectedJavaTypeName) {
            this.preHint = preHint;
            this.input = input;
            this.expectedJava = expectedJava;
            this.expectedHint = expectedHint;
            this.expectedJavaTypeName = expectedJavaTypeName;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        jsonValue = null;
    }

    private static Stream<SetJavaTypeCase> setJavaTypeAdditionalCases() {
        return Stream.of(// hint already set to Double, setJavaType(Float) -> only javaType changes
        new SetJavaTypeCase(Double.class, Float.class, Float.class, Double.class, null), // both null, setJavaType(null) -> both stay null
        new SetJavaTypeCase(null, null, null, null, null), // hint set to Long, setJavaType(Long) -> both become Long (hint unchanged)
        new SetJavaTypeCase(Long.class, Long.class, Long.class, Long.class, null), // hint null, first call setJavaType(Short) -> both become Short, verify name
        new SetJavaTypeCase(null, Short.class, Short.class, Short.class, "java.lang.Short"));
    }

    @Test
    void setJavaType_assignsJavaTypeAndHintWhenHintIsNull() {
        // GIVEN
        assertNull(jsonValue.getJavaType(), "javaType should start as null");
        assertNull(jsonValue.hintType, "hintType should start as null");
        // WHEN
        jsonValue.setJavaType(String.class);
        // THEN
        assertEquals(String.class, jsonValue.getJavaType(), "javaType must be set to the supplied class");
        assertEquals(String.class, jsonValue.hintType, "hintType must be set to the same class when it was previously null");
    }

    @Test
    void setJavaType_updatesJavaTypeOnlyWhenHintIsAlreadySet() {
        // GIVEN
        // manually set hintType
        jsonValue.setHintType(Integer.class);
        assertEquals(Integer.class, jsonValue.hintType, "pre‑condition: hintType must be Integer");
        // WHEN
        jsonValue.setJavaType(Double.class);
        // THEN
        assertEquals(Double.class, jsonValue.getJavaType(), "javaType must be updated to the new class");
        assertEquals(Integer.class, jsonValue.hintType, "hintType must remain unchanged when it was already set");
    }

    @Test
    void setJavaType_withNullLeavesHintUnchangedIfAlreadySet() {
        // GIVEN
        jsonValue.setHintType(Long.class);
        assertEquals(Long.class, jsonValue.hintType);
        // WHEN
        jsonValue.setJavaType(null);
        // THEN
        assertNull(jsonValue.getJavaType(), "javaType should become null");
        assertEquals(Long.class, jsonValue.hintType, "hintType must stay as Long when it was already non‑null");
    }

    @Test
    void setJavaType_withNullWhenHintIsNullSetsBothToNull() {
        // GIVEN
        assertNull(jsonValue.hintType);
        assertNull(jsonValue.getJavaType());
        // WHEN
        jsonValue.setJavaType(null);
        // THEN
        assertNull(jsonValue.getJavaType(), "javaType should stay null");
        assertNull(jsonValue.hintType, "hintType should stay null because it was null before");
    }

    @ParameterizedTest(name = "[{index}] preHint={0}, input={1}")
    @MethodSource("setJavaTypeAdditionalCases")
    void setJavaType_additionalScenarios(SetJavaTypeCase tc) {
        // GIVEN: optionally preset hintType
        if (tc.preHint != null) {
            jsonValue.setHintType(tc.preHint);
            assertEquals(tc.preHint, jsonValue.hintType, "Pre‑condition: hintType should be set to " + tc.preHint.getSimpleName());
        } else {
            assertNull(jsonValue.hintType, "Pre‑condition: hintType should be null");
        }
        // WHEN: invoke setJavaType with the supplied argument (may be null)
        jsonValue.setJavaType(tc.input);
        // THEN: verify javaType
        assertEquals(tc.expectedJava, jsonValue.getJavaType(), "javaType after setJavaType should match expected");
        // THEN: verify hintType
        assertEquals(tc.expectedHint, jsonValue.hintType, "hintType after setJavaType should match expected");
        // OPTIONAL: verify getJavaTypeName() when a name expectation is supplied
        if (tc.expectedJavaTypeName != null) {
            assertEquals(tc.expectedJavaTypeName, jsonValue.getJavaTypeName(), "getJavaTypeName() should return the fully‑qualified class name");
        }
    }
}
