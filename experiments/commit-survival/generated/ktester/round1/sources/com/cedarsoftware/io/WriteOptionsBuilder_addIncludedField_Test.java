import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addIncludedField_Test {

//     private WriteOptionsBuilder builder;

    class SampleClass {
    }

    class ClassA {
    }

    class ClassB {
    }

//     class ClassA {
    }

//     class ClassB {
    }

    // Simple placeholder classes used in the tests
//     class SampleClass {
    }

//     class ClassA {
    }

//     class ClassB {
    }

//     class SampleClass {
    }

//     class ClassA {
    }

//     class ClassB {
    }

//     class ClassA {
    }

//     class ClassB {
    }

    // Simple placeholder classes used in the tests
    @BeforeEach
    void setupBeforeEach() {
        // A fresh builder for each test guarantees isolation.
//         builder = new WriteOptionsBuilder();
    }

    /**
     * Supplies arguments for {@link #addIncludedFieldVariousScenarios}.
     *
     * <ul>
     *   <li>Single normal addition.</li>
     *   <li>Multiple distinct fields for the same class.</li>
     *   <li>Duplicate addition – the set must contain only one entry.</li>
     *   <li>Empty string as a field name – should be stored.</li>
     * </ul>
     */
    private static Stream<Arguments> normalAndDuplicateProvider() {
        class SampleClass {
        }
        class ClassA {
        }
        class ClassB {
        }
        return Stream.of(Arguments.of("single addition", SampleClass.class, List.of("fieldA"), Set.of("fieldA")), Arguments.of("multiple distinct fields", SampleClass.class, List.of("fieldA", "fieldB"), Set.of("fieldA", "fieldB")), Arguments.of("duplicate field addition", SampleClass.class, List.of("fieldDup", "fieldDup"), Set.of("fieldDup")), Arguments.of("empty field name", SampleClass.class, List.of(""), Set.of("")), Arguments.of("multiple classes – first class", ClassA.class, List.of("aField"), Set.of("aField")));
    }

//     @Test
//     void addIncludedFieldAddsSingleField() {
//         // GIVEN
//         Class<?> targetClass = String.class;
//         String fieldName = "value";
//         // WHEN
//         builder.addIncludedField(targetClass, fieldName);
//         WriteOptions options = builder.build();
//         // THEN
//         Set<String> included = options.getIncludedFields(targetClass);
//         assertNotNull(included, "Included fields set should not be null");
//         assertEquals(1, included.size(), "Exactly one field should be recorded");
//         assertTrue(included.contains(fieldName), "The field name should be present");
//     }

//     @Test
//     void addIncludedFieldAccumulatesMultipleFieldsForSameClass() {
//         // GIVEN
//         Class<?> targetClass = Integer.class;
//         String fieldOne = "first";
//         String fieldTwo = "second";
//         // WHEN
//         builder.addIncludedField(targetClass, fieldOne).addIncludedField(targetClass, fieldTwo);
//         WriteOptions options = builder.build();
//         // THEN
//         Set<String> included = options.getIncludedFields(targetClass);
//         assertNotNull(included);
//         assertEquals(2, included.size(), "Both fields should be recorded");
//         assertTrue(included.contains(fieldOne));
//         assertTrue(included.contains(fieldTwo));
//     }

    @Test
    void addIncludedFieldWithNullFieldNameThrows() {
        // GIVEN
        Class<?> targetClass = Object.class;
        String nullField = null;
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.addIncludedField(targetClass, nullField));
        assertTrue(ex.getMessage().contains("includedFieldName cannot be null"));
    }

//     @Test
//     void addIncludedFieldForDifferentClassesKeepsSeparateEntries() {
//         // GIVEN
//         Class<?> classA = Date.class;
//         Class<?> classB = BigDecimal.class;
//         String fieldA = "time";
//         String fieldB = "scale";
//         // WHEN
//         builder.addIncludedField(classA, fieldA);
//         builder.addIncludedField(classB, fieldB);
//         WriteOptions options = builder.build();
//         // THEN
//         Set<String> includedA = options.getIncludedFields(classA);
//         Set<String> includedB = options.getIncludedFields(classB);
//         assertNotNull(includedA);
//         assertNotNull(includedB);
//         assertEquals(1, includedA.size());
//         assertEquals(1, includedB.size());
//         assertTrue(includedA.contains(fieldA));
//         assertTrue(includedB.contains(fieldB));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("normalAndDuplicateProvider")
//     void addIncludedFieldVariousScenarios(String description, Class<?> clazz, List<String> fieldsToAdd, Set<String> expectedResult) {
//         // Add each field in order – the builder should handle duplicates gracefully.
//         for (String f : fieldsToAdd) {
//             builder.addIncludedField(clazz, f);
//         }
//         WriteOptions options = builder.build();
//         Set<String> actual = options.getIncludedFields(clazz);
//         assertNotNull(actual, "Resulting set must not be null");
//         assertEquals(expectedResult, actual, ("Included fields for " + clazz.getSimpleName()) + " do not match expectation");
//     }

//     @Test
//     void addIncludedFieldMultipleClassesIsolation() {
//         // GIVEN two different classes
//         class ClassA {
//         }
//         class ClassB {
//         }
//         builder.addIncludedField(ClassA.class, "aField").addIncludedField(ClassB.class, "bField").addIncludedField(ClassA.class, "anotherField");
//         WriteOptions options = builder.build();
//         // THEN each class has its own independent set
//         Set<String> aFields = options.getIncludedFields(ClassA.class);
//         Set<String> bFields = options.getIncludedFields(ClassB.class);
//         assertEquals(Set.of("aField", "anotherField"), aFields, "ClassA should contain both of its fields");
//         assertEquals(Set.of("bField"), bFields, "ClassB should contain only its own field");
//     }

    @Test
    void addIncludedFieldWithNullClassThrows() {
        // GIVEN
        Class<?> nullClass = null;
        String fieldName = "fieldX";
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> builder.addIncludedField(nullClass, fieldName));
        // The exact message is JVM‑dependent; we only assert that NPE is thrown.
        assertNotNull(npe);
    }
}