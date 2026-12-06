package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No Mockito usage, but kept from template
@ExtendWith(MockitoExtension.class)
class SingletonSet_contains_Test {

    // created with default constructor
    private SingletonSet<String> emptySet;

    // created with null argument
    private SingletonSet<String> nullElementSet;

    // created with a non‑null element
    private SingletonSet<String> populatedSet;

    /**
     * Simple wrapper whose {@code equals} ignores case.
     */
    private static final class CaseInsensitiveString {

        private final String value;

        CaseInsensitiveString(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj instanceof String) {
                return value.equalsIgnoreCase((String) obj);
            }
            if (obj instanceof CaseInsensitiveString) {
                return value.equalsIgnoreCase(((CaseInsensitiveString) obj).value);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(value);
        }
    }

    /**
     * Equality based on reference identity (==).
     */
    private static final class IdentityEqualsObject {

        private final int id;

        IdentityEqualsObject(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object obj) {
            return this == obj;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }

    /**
     * {@code equals} always throws {@link IllegalStateException}.
     */
    private static final class ThrowsEquals {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalStateException("equals always fails");
        }
    }

    /**
     * {@code equals} always throws {@link IllegalArgumentException}.
     */
    private static final class ThrowsIllegalArgument {

        @Override
        public boolean equals(Object obj) {
            throw new IllegalArgumentException("illegal argument in equals");
        }
    }

    /**
     * {@code equals} casts the argument without instanceof check, causing {@link ClassCastException}.
     */
    private static final class ThrowsClassCast {

        @Override
        public boolean equals(Object obj) {
            // Force a cast to a type that the argument is not guaranteed to be
            @SuppressWarnings("unused")
            String // will throw ClassCastException for non‑String
            s = (String) obj;
            return true;
        }
    }

    /**
     * Equals returns false for any comparison, including null.
     */
    private static final class NeverEquals {

        @Override
        public boolean equals(Object obj) {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // default constructor → element = UNINITIALIZED
        emptySet = new SingletonSet<>();
        // passing null → constructor treats it as UNINITIALIZED
        nullElementSet = new SingletonSet<>(null);
        // a regular populated set
        populatedSet = new SingletonSet<>("expected");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        emptySet = null;
        nullElementSet = null;
        populatedSet = null;
    }

    /**
     * Sets the private {@code element} field of the given set to {@code value}.
     */
    private static void setInternalElement(SingletonSet<?> set, Object value) throws Exception {
        Field elementField = SingletonSet.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(set, value);
    }

    /**
     * Resets the private {@code element} field to the sentinel {@code UNINITIALIZED}.
     */
    private static void resetToUninitialized(SingletonSet<?> set) throws Exception {
        Field uninitField = SingletonSet.class.getDeclaredField("UNINITIALIZED");
        uninitField.setAccessible(true);
        // static field
        Object UNINITIALIZED = uninitField.get(null);
        setInternalElement(set, UNINITIALIZED);
    }

    private static Stream<Arguments> branchCoverageProvider() throws Exception {
        // Helper sets
        SingletonSet<String> empty = new SingletonSet<>();
        SingletonSet<String> withFoo = new SingletonSet<>("foo");
        // same as withFoo
        SingletonSet<String> withFooCopy = new SingletonSet<>("foo");
        // Set whose internal element is explicitly set to null via reflection
        // any non‑null init
        SingletonSet<Object> nullElement = new SingletonSet<>(new Object());
        setInternalElement(nullElement, null);
        return Stream.of(// Set is empty (UNINITIALIZED) → always false
        Arguments.of("Set is empty (UNINITIALIZED)", empty, "anyValue", null, false), // Matching element
        Arguments.of("Set contains \"foo\" and argument is \"foo\"", withFoo, "foo", null, true), // Non‑matching element
        Arguments.of("Set contains \"foo\" but argument is \"bar\"", withFoo, "bar", null, false), // Argument null while element non‑null
        Arguments.of("Set contains \"foo\" and argument is null", withFoo, null, null, false), // Element is null → element.equals(null) throws NPE
        Arguments.of("Element explicitly set to null, argument null", nullElement, null, NullPointerException.class, null));
    }

    private static Stream<Arguments> additionalScenariosProvider() throws Exception {
        // 1. Case‑insensitive string
        SingletonSet<CaseInsensitiveString> ciSet = new SingletonSet<>(new CaseInsensitiveString("Foo"));
        // 2. Identity‑equals object
        SingletonSet<IdentityEqualsObject> identitySet = new SingletonSet<>(new IdentityEqualsObject(42));
        // 3. ThrowsEquals (always throws IllegalStateException)
        SingletonSet<ThrowsEquals> throwsEqualsSet = new SingletonSet<>(new ThrowsEquals());
        // 4. List equality
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        SingletonSet<List<Integer>> listSet = new SingletonSet<>(list);
        // 5. int[] array (reference equality)
        SingletonSet<int[]> arraySet = new SingletonSet<>(new int[] { 1, 2, 3 });
        // 6. Reset to UNINITIALIZED after having a value
        SingletonSet<String> resetSet = new SingletonSet<>("temp");
        resetToUninitialized(resetSet);
        // 7. Boolean.TRUE element
        SingletonSet<Boolean> booleanSet = new SingletonSet<>(Boolean.TRUE);
        // 8. Custom object whose equals returns false for null
        SingletonSet<NeverEquals> neverEqualsSet = new SingletonSet<>(new NeverEquals());
        return Stream.of(Arguments.of("Case‑insensitive equals (\"Foo\" vs \"foo\")", ciSet, "foo", null, true), Arguments.of("Identity‑equals object (different instances, same value)", identitySet, new IdentityEqualsObject(42), null, false), Arguments.of("ThrowsEquals propagates IllegalStateException", throwsEqualsSet, "any", IllegalStateException.class, null), Arguments.of("List element equality", listSet, Arrays.asList(1, 2, 3), null, true), Arguments.of("int[] array reference equality (different instances)", arraySet, new int[] { 1, 2, 3 }, null, false), Arguments.of("Reset to UNINITIALIZED after having a value", resetSet, "reset", null, false), Arguments.of("Boolean.TRUE equals new Boolean(true)", booleanSet, new Boolean(true), null, true), Arguments.of("Custom object returns false for null argument", neverEqualsSet, null, null, false));
    }

    private static Stream<Arguments> exceptionScenariosProvider() throws Exception {
        // Element set to null via reflection
        SingletonSet<Object> nullElement = new SingletonSet<>(new Object());
        setInternalElement(nullElement, null);
        // ThrowsIllegalArgument element
        SingletonSet<ThrowsIllegalArgument> illegalArgSet = new SingletonSet<>(new ThrowsIllegalArgument());
        // ThrowsClassCast element
        SingletonSet<ThrowsClassCast> classCastSet = new SingletonSet<>(new ThrowsClassCast());
        return Stream.of(Arguments.of("Element null → contains(\"anyValue\") throws NPE", nullElement, "anyValue", NullPointerException.class), Arguments.of("ThrowsIllegalArgument propagates IllegalArgumentException", illegalArgSet, "trigger", IllegalArgumentException.class), Arguments.of("ThrowsClassCast propagates ClassCastException", classCastSet, new Object(), ClassCastException.class));
    }

    @Test
    void containsReturnsFalseWhenSetIsEmpty() {
        assertFalse(emptySet.contains("anything"), "contains should return false when the set has not been initialized");
    }

    @Test
    void containsReturnsFalseWhenElementIsNull() {
        // The set was constructed with a null argument, which results in UNINITIALIZED
        assertFalse(nullElementSet.contains(null), "contains should return false when the internal element is UNINITIALIZED even if the argument is null");
        assertFalse(nullElementSet.contains("something"), "contains should return false for any argument when internal element is UNINITIALIZED");
    }

    @Test
    void containsReturnsTrueForMatchingElement() {
        assertTrue(populatedSet.contains("expected"), "contains should return true when the argument equals the stored element");
    }

    @Test
    void containsReturnsFalseForNonMatchingElement() {
        assertFalse(populatedSet.contains("different"), "contains should return false when the argument does not equal the stored element");
    }

    @Test
    void containsHandlesNullArgumentGracefully() {
        // The stored element is non‑null, so equals(null) will be false; method must not throw NPE
        assertFalse(populatedSet.contains(null), "contains should return false when argument is null and stored element is non‑null");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("branchCoverageProvider")
    void contains_branchCoverage(String description, SingletonSet<?> set, Object argument, Class<? extends Throwable> expectedException, Boolean expectedResult) throws Exception {
        if (expectedException != null) {
            // Expect an exception to be thrown
            assertThrows(expectedException, () -> set.contains(argument), "Expected exception: " + expectedException.getSimpleName());
        } else {
            // Normal boolean result
            assertEquals(expectedResult, set.contains(argument), "Unexpected result for argument: " + argument);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalScenariosProvider")
    void contains_additionalScenarios(String description, SingletonSet<?> set, Object argument, Class<? extends Throwable> expectedException, Boolean expectedResult) throws Exception {
        if (expectedException != null) {
            assertThrows(expectedException, () -> set.contains(argument), "Expected exception: " + expectedException.getSimpleName());
        } else {
            assertEquals(expectedResult, set.contains(argument), "Unexpected result for scenario: " + description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenariosProvider")
    void contains_exceptionScenarios(String description, SingletonSet<?> set, Object argument, Class<? extends Throwable> expectedException) throws Exception {
        assertThrows(expectedException, () -> set.contains(argument), "Expected exception for scenario: " + description);
    }
}