package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class JsonValue_setFinishedTarget_Test {

    /**
     * Concrete instance of the abstract {@link JsonValue} for testing.
     */
    private JsonValue jsonValue;

    /* --------------------------------------------------------------
     *  Helper class used for the custom object test case.
     * -------------------------------------------------------------- */
    private static class TestBean {

        private final String name;

        private final int value;

        TestBean(String name, int value) {
            this.name = name;
            this.value = value;
        }

        // Getters (not used by the test but make the bean realistic)
        public String getName() {
            return name;
        }

        public int getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of JsonValue.
        jsonValue = new JsonValue() {

            @Override
            public boolean isArray() {
                return false;
            }

            @Override
            public void clear() {
                // No-op for this test.
            }

            @Override
            public boolean isFinished() {
                return super.isFinished;
            }

            @Override
            public boolean isReference() {
                return false;
            }

            @Override
            public void setFinished() {
                super.isFinished = true;
            }

            @Override
            public void setHintType(Class<?> type) {
                super.hintType = type;
            }

            @Override
            public void setId(long id) {
                super.id = id;
            }

            @Override
            public void setJavaType(Class<?> type) {
                super.javaType = type;
            }

            @Override
            public void setReferenceId(Long id) {
                super.refId = id;
            }

            @Override
            public void setTarget(Object target) {
                super.target = target;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        jsonValue = null;
    }

    private static Stream<Arguments> provideNormalBehaviorCases() {
        return Stream.of(// String + true
        Arguments.of("testString", true), // Integer + false
        Arguments.of(42, false));
    }

    @Test
    void setFinishedTarget_updatesFieldsAndReturnsTarget() {
        // GIVEN
        String expectedTarget = "testString";
        boolean expectedFinished = true;
        // WHEN
        Object returned = jsonValue.setFinishedTarget(expectedTarget, expectedFinished);
        // THEN
        assertSame(expectedTarget, returned, "Method should return the supplied target object");
        assertSame(expectedTarget, jsonValue.getTarget(), "Target field should be set to the supplied object");
        assertEquals(expectedTarget.getClass(), jsonValue.getJavaType(), "javaType should match the class of the supplied object");
        assertTrue(jsonValue.isFinished(), "isFinished flag should reflect the supplied boolean");
    }

    @Test
    void setFinishedTarget_withNullTarget_throwsNullPointerException() {
        // GIVEN
        Object nullTarget = null;
        boolean finishedFlag = false;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> jsonValue.setFinishedTarget(nullTarget, finishedFlag), "Calling setFinishedTarget with a null target should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Group: setFinishedTarget - normal behavior
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] target={0}, finished={1}")
    @MethodSource("provideNormalBehaviorCases")
    void setFinishedTarget_normalBehavior(Object target, boolean finished) {
        // WHEN
        Object returned = jsonValue.setFinishedTarget(target, finished);
        // THEN
        assertSame(target, returned, "Method should return the supplied target object");
        assertSame(target, jsonValue.getTarget(), "Target field should be set to the supplied object");
        assertEquals(target.getClass(), jsonValue.getJavaType(), "javaType should match the class of the supplied object");
        assertEquals(finished, jsonValue.isFinished(), "isFinished flag should reflect the supplied boolean");
    }

    /* --------------------------------------------------------------
     *  Group: setFinishedTarget - null object handling
     * -------------------------------------------------------------- */
    @Test
    void setFinishedTarget_nullTarget_throwsNullPointerException() {
        // GIVEN
        Object nullTarget = null;
        boolean finishedFlag = false;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> jsonValue.setFinishedTarget(nullTarget, finishedFlag), "Calling setFinishedTarget with a null target should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Group: setFinishedTarget - array object
     * -------------------------------------------------------------- */
    @Test
    void setFinishedTarget_arrayObject_updatesFieldsCorrectly() {
        // GIVEN
        int[] array = new int[] { 1, 2, 3 };
        boolean finished = false;
        // WHEN
        Object returned = jsonValue.setFinishedTarget(array, finished);
        // THEN
        assertSame(array, returned, "Returned instance must be the same array");
        assertSame(array, jsonValue.getTarget(), "Target should be the supplied array");
        assertEquals(int[].class, jsonValue.getJavaType(), "javaType must be the array class (int[].class)");
        assertEquals(finished, jsonValue.isFinished(), "isFinished flag must match the supplied value");
    }

    /* --------------------------------------------------------------
     *  Group: setFinishedTarget - custom object type
     * -------------------------------------------------------------- */
    @Test
    void setFinishedTarget_customObject_updatesFieldsCorrectly() {
        // GIVEN
        TestBean bean = new TestBean("abc", 123);
        boolean finished = true;
        // WHEN
        Object returned = jsonValue.setFinishedTarget(bean, finished);
        // THEN
        assertSame(bean, returned, "Returned instance must be the same TestBean object");
        assertSame(bean, jsonValue.getTarget(), "Target should be the supplied TestBean");
        assertEquals(TestBean.class, jsonValue.getJavaType(), "javaType must be TestBean.class");
        assertTrue(jsonValue.isFinished(), "isFinished flag must be true");
    }

    /* --------------------------------------------------------------
     *  Group: setFinishedTarget - boolean flag variations
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] isFinished={1}")
    @CsvSource({ "'sample', false", "'sample', true" })
    void setFinishedTarget_booleanFlagVariations(String target, boolean finished) {
        // WHEN
        Object returned = jsonValue.setFinishedTarget(target, finished);
        // THEN
        assertSame(target, returned, "Returned object should be the same string instance");
        assertSame(target, jsonValue.getTarget(), "Target field should contain the supplied string");
        assertEquals(String.class, jsonValue.getJavaType(), "javaType must be String.class");
        assertEquals(finished, jsonValue.isFinished(), "isFinished flag must reflect the supplied boolean");
    }
}
