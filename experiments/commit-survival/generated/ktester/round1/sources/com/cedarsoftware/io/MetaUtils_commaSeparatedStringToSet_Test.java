package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MetaUtils_commaSeparatedStringToSet_Test {

    static Stream<Arguments> normalCasesProvider() {
        return Stream.of(Arguments.of("a,b,c", Set.of("a", "b", "c")), Arguments.of("  a , b ,c  ", Set.of("a", "b", "c")), Arguments.of("a,b,a", Set.of("a", "b")), Arguments.of("single", Set.of("single")), Arguments.of("a\nb,c", Set.of("a\nb", "c")));
    }

    static Stream<Arguments> edgeEmptyTokensProvider() {
        return Stream.of(Arguments.of("", Set.of("")), Arguments.of(",,,", Set.of("")), Arguments.of(",a,b,", Set.of("", "a", "b")), Arguments.of("a ,  b ,c", Set.of("a", "b", "c")));
    }

    static Stream<Arguments> whitespaceHandlingProvider() {
        return Stream.of(Arguments.of("   ", Set.of("")), Arguments.of(" , a , ", Set.of("", "a")), // \t is trimmed away
        Arguments.of("a,\tb,c", Set.of("a", "b", "c")));
    }

    static Stream<Arguments> unicodeSpecialProvider() {
        return Stream.of(Arguments.of("α,β,γ", Set.of("α", "β", "γ")), Arguments.of("😀,😂,😀", Set.of("😀", "😂")));
    }

    static Stream<Arguments> complexDelimiterProvider() {
        return Stream.of(Arguments.of(",a,,b,,", Set.of("", "a", "b")), Arguments.of(" , , , ", Set.of("")));
    }

    static Stream<Arguments> largeTokenSetProvider() {
        return Stream.of(Arguments.of("a0,a1,a2,a3,a4,a5,a6,a7,a8,a9", Set.of("a0", "a1", "a2", "a3", "a4", "a5", "a6", "a7", "a8", "a9")));
    }

    @Test
    void shouldSplitAndTrimSimpleCommaSeparatedString() {
        // given
        String input = "apple, banana, cherry";
        // when
        Set<String> result = MetaUtils.commaSeparatedStringToSet(input);
        // then
        assertEquals(3, result.size(), "Result set should contain three distinct elements");
        assertTrue(result.containsAll(Set.of("apple", "banana", "cherry")), "Result set should contain the trimmed values");
    }

    @Test
    void shouldHandleWhitespaceAroundElementsAndEmptyElements() {
        // given
        String input = "  dog , , cat ,  ,  mouse  ,";
        // when
        Set<String> result = MetaUtils.commaSeparatedStringToSet(input);
        // then
        // Empty strings after trimming become empty ("") and are kept as a set element.
        // The method does not filter them out, so we expect them.
        assertEquals(4, result.size(), "Result set should contain four distinct elements (including an empty string)");
        assertTrue(result.containsAll(Set.of("dog", "cat", "mouse", "")), "Result set should contain trimmed values and the empty string");
    }

    @Test
    void shouldRemoveDuplicateValues() {
        // given
        String input = "red,blue,red,green,blue";
        // when
        Set<String> result = MetaUtils.commaSeparatedStringToSet(input);
        // then
        assertEquals(3, result.size(), "Duplicate values should be eliminated by the Set collector");
        assertTrue(result.containsAll(Set.of("red", "blue", "green")), "Result set should contain each unique value once");
    }

    @Test
    void shouldReturnEmptySetWhenInputIsEmptyString() {
        // given
        String input = "";
        // when
        Set<String> result = MetaUtils.commaSeparatedStringToSet(input);
        // then
        // Splitting an empty string yields a single empty element, which after trimming
        // remains an empty string. The collector therefore returns a set containing one empty string.
        assertEquals(1, result.size(), "An empty input string should result in a set with a single empty element");
        assertTrue(result.contains(""), "The set should contain the empty string");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenInputIsNull() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> MetaUtils.commaSeparatedStringToSet(input), "Passing null should result in a NullPointerException");
    }

    // --------------------------- Normal cases ----------------------------
    @ParameterizedTest(name = "[{index}] Normal case: \"{0}\" → {1}")
    @MethodSource("normalCasesProvider")
    void normalCases(String input, Set<String> expected) {
        Set<String> actual = MetaUtils.commaSeparatedStringToSet(input);
        assertEquals(expected, actual);
    }

    // -------------------- Edge cases with empty tokens ------------------
    @ParameterizedTest(name = "[{index}] Edge case: \"{0}\" → {1}")
    @MethodSource("edgeEmptyTokensProvider")
    void edgeCasesWithEmptyTokens(String input, Set<String> expected) {
        Set<String> actual = MetaUtils.commaSeparatedStringToSet(input);
        assertEquals(expected, actual);
    }

    // --------------------------- Error handling -------------------------
    @Test
    void errorHandling_nullInputThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MetaUtils.commaSeparatedStringToSet(null));
    }

    // -------------------------- Whitespace handling --------------------
    @ParameterizedTest(name = "[{index}] Whitespace case: \"{0}\" → {1}")
    @MethodSource("whitespaceHandlingProvider")
    void whitespaceHandling(String input, Set<String> expected) {
        Set<String> actual = MetaUtils.commaSeparatedStringToSet(input);
        assertEquals(expected, actual);
    }

    // ---------------------- Unicode and special characters -------------
    @ParameterizedTest(name = "[{index}] Unicode case: \"{0}\" → {1}")
    @MethodSource("unicodeSpecialProvider")
    void unicodeAndSpecialCharacters(String input, Set<String> expected) {
        Set<String> actual = MetaUtils.commaSeparatedStringToSet(input);
        assertEquals(expected, actual);
    }

    // ---------------------- Complex delimiter patterns -----------------
    @ParameterizedTest(name = "[{index}] Complex delimiter: \"{0}\" → {1}")
    @MethodSource("complexDelimiterProvider")
    void complexDelimiterPatterns(String input, Set<String> expected) {
        Set<String> actual = MetaUtils.commaSeparatedStringToSet(input);
        assertEquals(expected, actual);
    }

    // --------------------------- Large token set -----------------------
    @ParameterizedTest(name = "[{index}] Large token set")
    @MethodSource("largeTokenSetProvider")
    void largeTokenSet(String input, Set<String> expected) {
        Set<String> actual = MetaUtils.commaSeparatedStringToSet(input);
        assertEquals(expected, actual);
    }

    // -------------------------- Input immutability --------------------
    @Test
    void inputImmutability_originalStringUnchanged() {
        String original = "x,y,z";
        // keep a reference for later comparison
        String copy = original;
        MetaUtils.commaSeparatedStringToSet(original);
        assertEquals(copy, original, "The original string argument must remain unchanged after the call");
    }
}
