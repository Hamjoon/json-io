package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class JsonObject_setFinishedTarget_Test {

    private JsonObject jsonObject;

    /**
     * Simple POJO used only for the “various object types” test.
     */
    private static final class Dummy {

        private final String name;

        private final int id;

        Dummy(String name, int id) {
            this.name = name;
            this.id = id;
        }

        // equals / hashCode are not required for the current tests,
        // but they make debugging easier if a test ever fails.
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Dummy))
                return false;
            Dummy dummy = (Dummy) o;
            return id == dummy.id && name.equals(dummy.name);
        }

        @Override
        public int hashCode() {
            return 31 * name.hashCode() + id;
        }
    }

    /**
     * Simple user‑defined class used in edge‑case testing.
     */
    private static final class CustomTarget {

        private final String data;

        CustomTarget(String data) {
            this.data = data;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomTarget))
                return false;
            CustomTarget that = (CustomTarget) o;
            return Objects.equals(data, that.data);
        }

        @Override
        public int hashCode() {
            return Objects.hash(data);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for every test
        jsonObject = new JsonObject();
    }

    /**
     * Helper that reads the protected {@code isFinished} field from {@link JsonValue}
     * using reflection.
     */
    private static boolean readIsFinishedFlag(JsonObject obj) throws Exception {
        Field f = JsonValue.class.getDeclaredField("isFinished");
        f.setAccessible(true);
        return (boolean) f.get(obj);
    }

    private static Stream<Arguments> basicFunctionalityCases() {
        return Stream.of(// 5 (Integer) true
        Arguments.of(Integer.valueOf(5), true), // null false
        Arguments.of(null, false), // new JsonObject() true
        Arguments.of(new JsonObject(), true), // "string value" false
        Arguments.of("string value", false), // new int[]{1,2,3} true
        Arguments.of(new int[] { 1, 2, 3 }, true), // new Object() true
        Arguments.of(new Object(), true), // second call overwriting previous state (5, false)
        Arguments.of(Integer.valueOf(5), false));
    }

    private static Stream<Arguments> edgeCases() {
        return Stream.of(// Boolean.TRUE false
        Arguments.of(Boolean.TRUE, false), // Double 3.14159 true
        Arguments.of(Double.valueOf(3.14159), true), // Long 1234567890123L false
        Arguments.of(Long.valueOf(1234567890123L), false), // Character 'c' true
        Arguments.of(Character.valueOf('c'), true), // empty String[] false
        Arguments.of(new String[0], false), // multi‑dimensional int[][] true
        Arguments.of(new int[][] { { 1, 2 }, { 3, 4 } }, true), // empty immutable List false
        Arguments.of(Collections.emptyList(), false), // mutable List ["a","b","c"] true
        Arguments.of(Arrays.asList("a", "b", "c"), true), // Map with entries false
        Arguments.of(new HashMap<String, Integer>() {

            {
                put("k1", 1);
                put("k2", 2);
            }
        }, false), // Custom user defined object true
        Arguments.of(new CustomTarget("payload"), true));
    }

    private static Stream<Arguments> stateTransitionCases() {
        return Stream.of(// first call: "first", false
        Arguments.of("first", false), // second call: "second", true
        Arguments.of("second", true), // third call: null, true
        Arguments.of(null, true), // fourth call: new int[]{9,8,7}, false
        Arguments.of(new int[] { 9, 8, 7 }, false));
    }

    @Test
    void setFinishedTarget_returnsSuppliedObject_andStoresTarget() {
        String payload = "payload";
        // Act
        Object returned = jsonObject.setFinishedTarget(payload, true);
        // Assert
        assertSame(payload, returned, "Returned object must be the same as the supplied one");
        assertSame(payload, jsonObject.getTarget(), "The internal target must be the same instance that was supplied");
    }

    @Test
    void setFinishedTarget_canReplaceExistingTarget() {
        String first = "first";
        String second = "second";
        // first call
        Object r1 = jsonObject.setFinishedTarget(first, false);
        assertSame(first, r1);
        assertSame(first, jsonObject.getTarget());
        // second call – replace the target
        Object r2 = jsonObject.setFinishedTarget(second, true);
        assertSame(second, r2);
        assertSame(second, jsonObject.getTarget(), "After a second call the stored target must be the new object");
    }

    @Test
    void setFinishedTarget_acceptsNullTarget() {
        // Act
        Object returned = jsonObject.setFinishedTarget(null, true);
        // Assert
        assertNull(returned, "When null is supplied the method must return null");
        assertNull(jsonObject.getTarget(), "The internal target must also be null after setting a null value");
    }

    @Test
    void setFinishedTarget_booleanFlagDoesNotAffectReturnedValue() {
        String payload = "value";
        // false flag
        Object rFalse = jsonObject.setFinishedTarget(payload, false);
        assertSame(payload, rFalse);
        // true flag – same payload, different flag
        Object rTrue = jsonObject.setFinishedTarget(payload, true);
        assertSame(payload, rTrue);
    }

    @Test
    void setFinishedTarget_withVariousObjectTypes() {
        // Integer
        Integer intObj = 42;
        assertSame(intObj, jsonObject.setFinishedTarget(intObj, true));
        assertSame(intObj, jsonObject.getTarget());
        // Custom POJO
        Dummy dummy = new Dummy("alpha", 7);
        assertSame(dummy, jsonObject.setFinishedTarget(dummy, false));
        assertSame(dummy, jsonObject.getTarget());
    }

    /* ---------- BASIC FUNCTIONALITY ---------- */
    @ParameterizedTest(name = "[{index}] basic: o={0}, isFinished={1}")
    @MethodSource("basicFunctionalityCases")
    void setFinishedTarget_basicFunctionality(Object target, boolean flag) throws Exception {
        Object returned = jsonObject.setFinishedTarget(target, flag);
        // returned object must be the exact same instance (or null)
        assertSame(target, returned, "Returned object must be the same instance supplied");
        // internal target must be readable via getTarget()
        assertSame(target, jsonObject.getTarget(), "Internal target (via getTarget) must match supplied instance");
        // isFinished flag must be stored correctly
        assertEquals(flag, readIsFinishedFlag(jsonObject), "isFinished flag should reflect the value passed to setFinishedTarget");
    }

    /* ---------- EDGE CASES ---------- */
    @ParameterizedTest(name = "[{index}] edge: o={0}, isFinished={1}")
    @MethodSource("edgeCases")
    void setFinishedTarget_edgeCases(Object target, boolean flag) throws Exception {
        Object returned = jsonObject.setFinishedTarget(target, flag);
        assertSame(target, returned);
        assertSame(target, jsonObject.getTarget());
        assertEquals(flag, readIsFinishedFlag(jsonObject));
    }

    /* ---------- STATE TRANSITION ---------- */
    @ParameterizedTest(name = "[{index}] transition: o={0}, isFinished={1}")
    @MethodSource("stateTransitionCases")
    void setFinishedTarget_stateTransition(Object target, boolean flag) throws Exception {
        // The method is called sequentially; the JsonObject instance persists across
        // the three calls within the same test method, mimicking the original scenario.
        Object returned = jsonObject.setFinishedTarget(target, flag);
        assertSame(target, returned);
        assertSame(target, jsonObject.getTarget());
        assertEquals(flag, readIsFinishedFlag(jsonObject));
    }
}