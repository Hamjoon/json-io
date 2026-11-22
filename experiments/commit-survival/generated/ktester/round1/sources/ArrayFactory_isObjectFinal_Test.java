package com.cedarsoftware.io.factory;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ArrayFactory_isObjectFinal_Test {

    /**
     * The class type used to construct the ArrayFactory instance.
     */
    private static final Class<?> ARRAY_TYPE = String[].class;

    /**
     * Instance under test.
     */
    private ArrayFactory<?> factory;

    @BeforeEach
    void setupBeforeEach() {
        // The real ArrayFactory does not require any constructor arguments,
        // but the test framework supplies the array component type for clarity.
        factory = new ArrayFactory<>(ARRAY_TYPE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        factory = null;
    }

    /**
     * Supplies test data for {@link #isObjectFinal_Parameterized(String, boolean)}.
     *
     * @return a stream of arguments: description and expected boolean result.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> isObjectFinalProvider() {
        // The JSON test case states that the expected result is true.
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("Verify that ArrayFactory.isObjectFinal() always returns true, as the method contains no conditional logic and is expected to indicate that objects created by this factory are final.", true));
    }

    @Test
    void isObjectFinal_ShouldAlwaysReturnTrue() {
        // given – factory is already instantiated in @BeforeEach
        // when
        boolean result = factory.isObjectFinal();
        // then
        assertTrue(result, "ArrayFactory.isObjectFinal() must always return true");
    }

    @Test
    void isObjectFinal_MultipleCalls_ShouldConsistentlyReturnTrue() {
        // given – factory is already instantiated
        // when / then – call the method several times and assert each result
        for (int i = 0; i < 5; i++) {
            assertTrue(factory.isObjectFinal(), "ArrayFactory.isObjectFinal() should consistently return true on call #" + (i + 1));
        }
    }

    /**
     * Parameterised test driven by the JSON test case supplied in the task description.
     *
     * <p>Even though the method has no input parameters, the test structure mirrors the
     * provided JSON format, making it straightforward to extend with additional cases.</p>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("isObjectFinalProvider")
    void isObjectFinal_Parameterized(String description, boolean expected) {
        // when
        boolean actual = factory.isObjectFinal();
        // then
        assertEquals(expected, actual, description);
    }
}
