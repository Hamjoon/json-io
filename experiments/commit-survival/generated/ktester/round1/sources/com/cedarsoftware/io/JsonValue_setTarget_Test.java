package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;
import java.util.stream.Stream;

class JsonValue_setTarget_Test {

    private JsonValue jsonValue;

    /**
     * Concrete implementation of the abstract {@link JsonValue} for testing purposes.
     */
    private static class TestJsonValue extends JsonValue {

        @Override
        public boolean isArray() {
            return false;
        }
        // The remaining abstract / concrete methods are inherited unchanged.
    }

    /**
     * Simple subclass used for the “subclass instance” test case.
     */
    private static class MySubClass {
        // empty – we only need its runtime class
    }

    @BeforeEach
    void setupBeforeEach() {
        jsonValue = new TestJsonValue();
    }

    /**
     * Provides a range of non‑null objects together with the expected
     * {@code javaType} that {@link JsonValue#setTarget(Object)} should record.
     */
    private static Stream<Arguments> nonNullTargetProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(123), Integer.class), Arguments.of("sample text", String.class), Arguments.of(new int[] { 1, 2, 3 }, int[].class), Arguments.of(Arrays.asList("a", "b"), Arrays.asList("a", "b").getClass()), Arguments.of(new MySubClass(), MySubClass.class));
    }

    @Test
    void setTarget_NonNull_SetsTargetAndJavaType() {
        // given
        String expectedTarget = "test string";
        // when
        jsonValue.setTarget(expectedTarget);
        // then
        assertSame(expectedTarget, jsonValue.getTarget(), "The target object should be stored unchanged.");
        assertEquals(String.class, jsonValue.getJavaType(), "The javaType should be set to the class of the target object.");
    }

    @Test
    void setTarget_Null_DoesNotChangeJavaTypeAndClearsTarget() {
        // given: first set a non‑null target to establish a javaType
        jsonValue.setTarget(123);
        assertEquals(Integer.class, jsonValue.getJavaType(), "Pre‑condition: javaType should be Integer after first setTarget.");
        // when: set a null target
        jsonValue.setTarget(null);
        // then
        assertNull(jsonValue.getTarget(), "Target should be cleared (null) when setTarget(null) is called.");
        assertEquals(Integer.class, jsonValue.getJavaType(), "javaType must remain unchanged when a null target is supplied.");
    }

    @Test
    void setTarget_NullOnFreshInstance_LeavesJavaTypeNull() {
        // when
        jsonValue.setTarget(null);
        // then
        assertNull(jsonValue.getTarget(), "Target should be null.");
        assertNull(jsonValue.getJavaType(), "javaType should stay null when no prior target existed.");
    }

    @ParameterizedTest(name = "setTarget with {0} should store target and set javaType to {1}")
    @MethodSource("nonNullTargetProvider")
    void setTarget_NonNull_VariousObjects(Object target, Class<?> expectedJavaType) {
        // when
        jsonValue.setTarget(target);
        // then
        assertSame(target, jsonValue.getTarget(), "The target field must contain the exact object supplied.");
        assertEquals(expectedJavaType, jsonValue.getJavaType(), "javaType must match the runtime class of the supplied object.");
    }

    @Test
    void setTarget_ReplaceExistingTarget_UpdatesBothFields() {
        // first assignment
        jsonValue.setTarget("first");
        assertEquals("first", jsonValue.getTarget());
        assertEquals(String.class, jsonValue.getJavaType());
        // second assignment – should overwrite previous state
        jsonValue.setTarget(Long.valueOf(999L));
        assertEquals(Long.valueOf(999L), jsonValue.getTarget());
        assertEquals(Long.class, jsonValue.getJavaType());
        // verify that unrelated fields stay at their defaults
        assertFalse(jsonValue.isFinished(), "isFinished should remain false");
        assertEquals(-1L, jsonValue.getId(), "id should remain at default -1");
        assertNull(jsonValue.getReferenceId(), "refId should remain null");
    }

    @Test
    void setTarget_DoesNotAffectUnrelatedFields() {
        // capture default state before the call
        boolean defaultFinished = jsonValue.isFinished();
        long defaultId = jsonValue.getId();
        Long defaultRefId = jsonValue.getReferenceId();
        // when
        jsonValue.setTarget(Boolean.TRUE);
        // then – target & javaType are updated
        assertEquals(Boolean.TRUE, jsonValue.getTarget());
        assertEquals(Boolean.class, jsonValue.getJavaType());
        // and the unrelated fields are unchanged
        assertEquals(defaultFinished, jsonValue.isFinished(), "isFinished must not be modified by setTarget");
        assertEquals(defaultId, jsonValue.getId(), "id must not be modified by setTarget");
        assertEquals(defaultRefId, jsonValue.getReferenceId(), "refId must not be modified by setTarget");
    }
}
