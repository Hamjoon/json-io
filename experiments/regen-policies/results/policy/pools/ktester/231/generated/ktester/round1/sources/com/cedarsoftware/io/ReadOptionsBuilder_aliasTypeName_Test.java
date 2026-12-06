import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_aliasTypeName_Test {

    class OtherClass {
    }

//     class OtherClass {
    }

    /**
     * A simple class used only for alias‑testing.
     */
    static class SampleClass {
    }

//     class OtherClass {
    }

    @AfterEach
    void teardownAfterEach() {
        // Remove any permanent alias that might have been added during a test.
        // The pattern matches everything to be safe.
//         ReadOptionsBuilder.removePermanentAliasTypeNamesMatching(".*");
    }

    static Stream<Arguments> invalidArgumentProvider() {
        return Stream.of(Arguments.of(null, "SomeAlias", NullPointerException.class), Arguments.of(Date.class, null, NullPointerException.class), Arguments.of(Integer.class, "", IllegalArgumentException.class), Arguments.of(Character.class, "   ", IllegalArgumentException.class), Arguments.of(UUID.class, "java.util.UUID", IllegalArgumentException.class), Arguments.of(Long.class, "Line\nBreakAlias", IllegalArgumentException.class), Arguments.of(null, null, NullPointerException.class));
    }

    static Stream<Arguments> validAliasProvider() {
        // generate a 1000‑character alias
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append('a');
        }
        String longAlias = sb.toString();
        return Stream.of(Arguments.of(List.class, " List Alias "), Arguments.of(Map.class, "!@#$%^&*()_+"), Arguments.of(BigDecimal.class, longAlias), Arguments.of(int.class, "intAlias"), Arguments.of(String[].class, "StringArrayAlias"), Arguments.of(Map.Entry.class, "MapEntryAlias"), Arguments.of(Boolean.class, "CaseAlias"), Arguments.of(Byte.class, "casealias"));
    }

    /**
     * Verify that a class name alias added via {@code aliasTypeName(Class, String)}
     * is present in the built {@link ReadOptions} instance.
     */
//     @Test
//     void testAliasTypeNameAddsMapping() {
//         // given
//         String alias = "myAlias";
//         // when
//         ReadOptions options = new ReadOptionsBuilder().aliasTypeName(ReadOptionsBuilder_aliasTypeName_Test.SampleClass.class, alias).build();
//         // then
//         Assertions.assertEquals(ReadOptionsBuilder_aliasTypeName_Test.SampleClass.class.getName(), options.getAliasTypeNames().get(alias), "Alias should resolve to the SampleClass name");
//     }

    /**
     * Verify that adding the same alias for the same class does not corrupt the
     * internal mapping and does not throw an exception.
     */
//     @Test
//     void testDuplicateAliasForSameClassIsIdempotent() {
//         String alias = "duplicateAlias";
//         // first registration
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName(ReadOptionsBuilder_aliasTypeName_Test.SampleClass.class, alias);
//         // second registration – same class, same alias
//         builder.aliasTypeName(ReadOptionsBuilder_aliasTypeName_Test.SampleClass.class, alias);
//         ReadOptions options = builder.build();
//         Assertions.assertEquals(ReadOptionsBuilder_aliasTypeName_Test.SampleClass.class.getName(), options.getAliasTypeNames().get(alias), "Alias should still resolve to the SampleClass name after duplicate registration");
//     }

    /**
     * Verify that attempting to register the same alias for a *different* class
     * results in an {@link IllegalArgumentException}.  The builder uses the
     * private {@code addUniqueAlias} method which enforces uniqueness.
     */
//     @Test
//     void testDuplicateAliasForDifferentClassThrows() {
//         class OtherClass {
//         }
//         String alias = "conflictAlias";
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName(ReadOptionsBuilder_aliasTypeName_Test.SampleClass.class, alias);
//         // The second call should fail because the alias is already bound to a different type.
//         IllegalArgumentException thrown = Assertions.assertThrows(IllegalArgumentException.class, () -> {
//             builder.aliasTypeName(OtherClass.class, alias);
//         });
//         Assertions.assertTrue(thrown.getMessage().contains(alias), "Exception message should mention the conflicting alias");
//     }

//     @Test
//     void testAliasTypeNameReturnsSameBuilder() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         ReadOptionsBuilder returned = builder.aliasTypeName(String.class, "StringAlias");
//         Assertions.assertSame(builder, returned, "Method should return the same builder for chaining");
//     }

//     @Test
//     void testAliasIsRecorded() {
//         String alias = "myAlias";
//         ReadOptions options = new ReadOptionsBuilder().aliasTypeName(ReadOptionsBuilder_aliasTypeName_Test.SampleClass.class, alias).build();
//         Assertions.assertEquals(ReadOptionsBuilder_aliasTypeName_Test.SampleClass.class.getName(), options.getAliasTypeNames().get(alias), "Alias should resolve to the SampleClass name");
//     }

//     @ParameterizedTest(name = "{index}: type={0}, alias={1}, expected={2}")
//     @MethodSource("invalidArgumentProvider")
//     void testInvalidArguments(Class<?> type, String alias, Class<? extends Throwable> expectedException) {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         Assertions.assertThrows(expectedException, () -> builder.aliasTypeName(type, alias), () -> "Expected " + expectedException.getSimpleName() + " for type=" + type + ", alias=" + alias);
//     }

//     @Test
//     void testMultipleDistinctAliasesForSameType() {
//         String alias1 = "ZoneAlias1";
//         String alias2 = "ZoneAlias2";
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName(ZoneId.class, alias1).aliasTypeName(ZoneId.class, alias2);
//         ReadOptions options = builder.build();
//         Assertions.assertEquals(ZoneId.class.getName(), options.getAliasTypeNames().get(alias1), "First alias should resolve to ZoneId");
//         Assertions.assertEquals(ZoneId.class.getName(), options.getAliasTypeNames().get(alias2), "Second alias should also resolve to ZoneId");
//     }

//     @ParameterizedTest(name = "{index}: type={0}, alias={1}")
//     @MethodSource("validAliasProvider")
//     void testVariousValidAliases(Class<?> type, String alias) {
//         ReadOptions options = new ReadOptionsBuilder().aliasTypeName(type, alias).build();
//         Assertions.assertEquals(type.getName(), options.getAliasTypeNames().get(alias), () -> "Alias '" + alias + "' should map to " + type.getName());
//     }

//     @Test
//     void testConflictWithPermanentAlias() {
//         String permanentAlias = "PermanentAlias";
//         // Register a permanent alias for LocalDate
//         ReadOptionsBuilder.addPermanentAlias(LocalDate.class, permanentAlias);
//         // Attempt to register the same alias for a different class – must fail
//         IllegalArgumentException thrown = Assertions.assertThrows(IllegalArgumentException.class, () -> new ReadOptionsBuilder().aliasTypeName(LocalDateTime.class, permanentAlias));
//         Assertions.assertTrue(thrown.getMessage().contains(permanentAlias), "Exception should mention the permanent alias");
//     }
}