# Table 1. Survival by event

Cells show methods passing at the index. Rows are t, the last index and every index where a count changed.

| Index | Date | Subject | Dev | Ouédraogo | KTester | TestPilot |
|---:|---|---|---:|---:|---:|---:|
| 0 | 2024-10-13 | t = 4.30.0 | 1015 (100.0%) | 1114 (100.0%) | 2105 (100.0%) | 1097 (100.0%) |
| 1 | 2024-10-17 | - Updated to use ClassUtilities.classLoader(clazz.class) to be to choose the json-io module class loader. | 1014 (99.9%) | 1113 (99.9%) | 2100 (99.8%) | 1096 (99.9%) |
| 2 | 2024-10-17 | Simplifying array processing in json-io | 912 (89.9%) | 1059 (95.1%) | 2064 (98.1%) | 1094 (99.7%) |
| 3 | 2024-10-25 | JsonParser - resolving [] after close array ] is processed. Working toward eliminating 2nd pass through graph. | 912 (89.9%) | 1059 (95.1%) | 2063 (98.0%) | 1094 (99.7%) |
| 5 | 2024-10-26 | Moving closer to complete resolution of Java objects during parsing | 912 (89.9%) | 1036 (93.0%) | 1972 (93.7%) | 1094 (99.7%) |
| 8 | 2024-11-08 | - @id can be any Number type | 912 (89.9%) | 1036 (93.0%) | 1962 (93.2%) | 1094 (99.7%) |
| 9 | 2024-11-10 | @items, @keys, and @enum are no longer placed into the jsonStore - these are explicit fields on JsonObject now. | 905 (89.2%) | 1016 (91.2%) | 1919 (91.2%) | 1084 (98.8%) |
| 10 | 2024-11-11 | JsonObject improvements | 895 (88.2%) | 1016 (91.2%) | 1876 (89.1%) | 1075 (98.0%) |
| 11 | 2024-11-17 | JsonObject.size() is now the true size of the JsonObject, and getLength() has been deprecated and getLenientSize() has been removed. | 896 (88.3%) | 1016 (91.2%) | 1878 (89.2%) | 1075 (98.0%) |
| 12 | 2024-11-17 | simple clean ups | 896 (88.3%) | 1015 (91.1%) | 1868 (88.7%) | 1075 (98.0%) |
| 22 | 2024-11-24 | - Write complex enums without the annonymous class name, but find the appropriate parent enough, because the annonymous class name .getClass().isEnum() is false. | 896 (88.3%) | 1015 (91.1%) | 1852 (88.0%) | 1072 (97.7%) |
| 23 | 2024-11-24 | Removed Optional from getClassIfEnum() | 863 (85.0%) | 1007 (90.4%) | 1850 (87.9%) | 1068 (97.4%) |
| 24 | 2024-11-24 | Removed Optional, not a fan of it. | 863 (85.0%) | 993 (89.1%) | 1850 (87.9%) | 1068 (97.4%) |
| 39 | 2025-01-14 | Simplified factory classes. | 808 (79.6%) | 939 (84.3%) | 1702 (80.9%) | 991 (90.3%) |
| 46 | 2025-01-21 |   * New custom `ClassFactory` classes are easier to write:     * See [examples](user-guide.md#classfactory-and-customwriter-examples)   * `ByteBuffer` and `CharBuffer` now natively supported.   * `CompactMap` supported added via `CompactMapFactory` and `CompactMapWriter`.   * `Sealable*` tests moved from `java-util` to `json-io` (and so have the `Sealable*` classes). | 805 (79.3%) | 938 (84.2%) | 1707 (81.1%) | 991 (90.3%) |
| 47 | 2025-02-01 | Time and Date classes compressed down to single String field | 738 (72.7%) | 928 (83.3%) | 1704 (81.0%) | 991 (90.3%) |
| 48 | 2025-02-03 | - All older Java date-time and newer temporal classes output in single String in Map format - Formatters default to more industry standard formats - Many new test cases added | 725 (71.4%) | 844 (75.8%) | 1678 (79.7%) | 977 (89.1%) |
| 49 | 2025-02-08 | Added support for Pattern and Currency | 735 (72.4%) | 844 (75.8%) | 1678 (79.7%) | 977 (89.1%) |
| 50 | 2025-02-08 | Uniformizing Writers ahead of making them data-driven (config-driven) | 735 (72.4%) | 844 (75.8%) | 1677 (79.7%) | 977 (89.1%) |
| 55 | 2025-02-11 | Replaced hintType (Class) with fullType (Type) in JsonValue. Now the full Generic information is kept | 735 (72.4%) | 813 (73.0%) | 1645 (78.1%) | 975 (88.9%) |
| 58 | 2025-02-12 | Migrating Class to Type | 735 (72.4%) | 813 (73.0%) | 1645 (78.1%) | 974 (88.8%) |
| 60 | 2025-02-12 | Migrating Class to Type | 734 (72.3%) | 813 (73.0%) | 1645 (78.1%) | 974 (88.8%) |
| 61 | 2025-02-12 | Migrating Class to Type | 735 (72.4%) | 813 (73.0%) | 1645 (78.1%) | 974 (88.8%) |
| 63 | 2025-02-16 | Down to 10 calls to jsonObj.getJavaType left.  Still a few places Type not being set | 735 (72.4%) | 813 (73.0%) | 1644 (78.1%) | 974 (88.8%) |
| 65 | 2025-02-16 | - TypeUtilities added. - Down to 4 main uses of jsonValue.getJavaType() - need to eliminate those 4 then we can remove the javaType field. | 735 (72.4%) | 813 (73.0%) | 1641 (78.0%) | 974 (88.8%) |
| 66 | 2025-02-16 | 2 failing tests related to CompactMap - It is not locating the CustomReader for it. | 733 (72.2%) | 813 (73.0%) | 1589 (75.5%) | 973 (88.7%) |
| 67 | 2025-02-17 | javaType (and hintType) removed from JsonObject.  It now has Type (getType/setType). | 735 (72.4%) | 813 (73.0%) | 1589 (75.5%) | 973 (88.7%) |
| 79 | 2025-02-24 | #### 4.50 Major Improvements to Type Resolution and API Usability * **Enhanced Type System Support**   * `json-io` now leverages `java-util`'s sophisticated `TypeUtilities` framework to provide comprehensive resolution of complex Java generics:       * Full support for `ParameterizedTypes` (e.g., `Map<String, List<Person>>`)       * Proper handling of `GenericArrayTypes` for arrays with generic components       * Resolution of `TypeVariables` in generic class hierarchies       * Support for `WildcardTypes` (`? extends`, `? super`) in generic declarations       * These improvements enable more accurate field type inferencing during Java object resolution, particularly for complex nested generic structures. * **New Type-Aware API Capabilities**   * Added advanced type specification via the new `TypeHolder` class:       * Enables capturing and preserving full generic type information at runtime       * Allows specifying complex parameterized types as deserialization targets       * Example: `new TypeHolder<Map<String, List<Person>>>() {}`   * The `JsonIo` class now accepts `TypeHolder` instances, allowing precise type targeting beyond what's possible with raw `Class` references alone. * **Fluent Builder API for Improved Developer Experience**   * Introduced a new fluent builder pattern through the `JsonIo.toJava()` API family:       * More intuitive, chainable API that clearly separates the input source from the target type       * Provides dedicated methods for different input types (String, InputStream, JsonObject)       * Offers type-specific terminal operations:           * `asClass(Class<T>)` for simple class-based conversion           * `asType(TypeHolder<T>)` for generic type conversion       * Examples:         ```java         // Simple class conversion         Person person = JsonIo.toJava(jsonString, options).asClass(Person.class); | 735 (72.4%) | 776 (69.7%) | 1627 (77.3%) | 973 (88.7%) |
| 88 | 2025-02-28 | More robust field injector and access | 735 (72.4%) | 772 (69.3%) | 1627 (77.3%) | 973 (88.7%) |
| 96 | 2025-03-06 | - updated to 4.50.0 - consuming java-util 3.1.1 | 734 (72.3%) | 772 (69.3%) | 1602 (76.1%) | 943 (86.0%) |
| 98 | 2025-03-09 | - Improved CompactMap and CompactSet JSON format. - Added many new tests. | 732 (72.1%) | 772 (69.3%) | 1602 (76.1%) | 945 (86.1%) |
| 102 | 2025-03-24 | - removed unused ClassFactories. - added ability to specify notCustmoRead/Written classes in notCustomRead.txt and notCustomWritten.txt | 724 (71.3%) | 772 (69.3%) | 1575 (74.8%) | 932 (85.0%) |
| 104 | 2025-04-30 | updated readme.md, pom.xml, and changelog.md | 724 (71.3%) | 772 (69.3%) | 1575 (74.8%) | 934 (85.1%) |
| 106 | 2025-05-26 | updated to depend on java-util 3.3.2 | 724 (71.3%) | 771 (69.2%) | 1575 (74.8%) | 934 (85.1%) |
| 110 | 2025-06-17 | added CODE_REVIEW.md and agents.md | 724 (71.3%) | 772 (69.3%) | 1575 (74.8%) | 934 (85.1%) |
| 118 | 2025-06-18 | Merge pull request #316 from jdereg/codex/check-if-gettype/settype-called-during-parsing | 437 (43.1%) | 772 (69.3%) | 1573 (74.7%) | 931 (84.9%) |
| 119 | 2025-06-18 | Merge pull request #317 from jdereg/codex/fix-type-resolution-in-jsonobject-parsing | 532 (52.4%) | 772 (69.3%) | 1573 (74.7%) | 931 (84.9%) |
| 120 | 2025-06-18 | Merge pull request #318 from jdereg/codex/fix-root-cause-of-174-test-errors | 724 (71.3%) | 772 (69.3%) | 1575 (74.8%) | 934 (85.1%) |
| 142 | 2025-06-18 | Merge pull request #339 from jdereg/codex/fix-test-failure-for-getuniquefieldname | 723 (71.2%) | 772 (69.3%) | 1575 (74.8%) | 934 (85.1%) |
| 143 | 2025-06-18 | Merge pull request #340 from jdereg/codex/fix-test-for-injectorgetuniquefieldname | 724 (71.3%) | 772 (69.3%) | 1575 (74.8%) | 934 (85.1%) |
| 181 | 2025-06-19 | Merge pull request #377 from jdereg/codex/fix-testwriteenumsasstring-failure | 724 (71.3%) | 772 (69.3%) | 1574 (74.8%) | 934 (85.1%) |
| 186 | 2025-06-19 | fixesfixes | 724 (71.3%) | 772 (69.3%) | 1570 (74.6%) | 930 (84.8%) |
| 193 | 2025-06-19 | Merge pull request #387 from jdereg/codex/fix-enum-round-trip-test-failure | 724 (71.3%) | 772 (69.3%) | 1571 (74.6%) | 930 (84.8%) |
| 231 | 2025-06-21 | using new java-util 3.5.0 | 724 (71.3%) | 772 (69.3%) | 1562 (74.2%) | 929 (84.7%) |
| 233 | 2025-06-22 | simplifying newInstance() API while adding more capability (respecting parameters if they exist - being developed) | 724 (71.3%) | 772 (69.3%) | 1570 (74.6%) | 930 (84.8%) |
| 234 | 2025-06-22 | simplifying newInstance() API while adding more capability (respecting parameters if they exist - being developed) | 724 (71.3%) | 772 (69.3%) | 1562 (74.2%) | 929 (84.7%) |
| 235 | 2025-06-22 | Generalized the convertArgs to work with both Methods or Constructors (Executale's) | 724 (71.3%) | 772 (69.3%) | 1554 (73.8%) | 929 (84.7%) |
| 240 | 2025-06-23 | updates | 724 (71.3%) | 772 (69.3%) | 1556 (73.9%) | 929 (84.7%) |
| 252 | 2025-06-24 | making more efficient - less code doing more | 724 (71.3%) | 772 (69.3%) | 1552 (73.7%) | 929 (84.7%) |
| 267 | 2025-06-26 | Optimize putAll() with bulk operations and hash invalidation optimization | 724 (71.3%) | 772 (69.3%) | 1551 (73.7%) | 928 (84.6%) |
| 280 | 2025-06-26 | Optimize ObjectResolver.traverseCollection() with early null exits and reduced getClass() calls | 724 (71.3%) | 772 (69.3%) | 1550 (73.6%) | 928 (84.6%) |
| 286 | 2025-06-28 | minor changes | 724 (71.3%) | 772 (69.3%) | 1547 (73.5%) | 927 (84.5%) |
| 287 | 2025-06-28 | Fix critical security vulnerabilities in type casting and validation | 724 (71.3%) | 765 (68.7%) | 1545 (73.4%) | 924 (84.2%) |
| 289 | 2025-06-29 | Security: Add permanent security limits for ReadOptions | 724 (71.3%) | 730 (65.5%) | 1523 (72.4%) | 926 (84.4%) |
| 290 | 2025-06-29 | added configuration for all security settings, removed hard-coded constants, all readOption/writeOptions have their global "addPermanent" versions. | 724 (71.3%) | 728 (65.4%) | 1504 (71.4%) | 919 (83.8%) |
| 291 | 2025-06-29 | ENHANCEMENT: Modernize public API generics and fix exception deserialization | 724 (71.3%) | 728 (65.4%) | 1507 (71.6%) | 920 (83.9%) |
| 292 | 2025-06-30 | Enhancement: Add automatic DTO support via enhanced Converter integration | 724 (71.3%) | 727 (65.3%) | 1498 (71.2%) | 919 (83.8%) |
| 293 | 2025-07-06 | Reduce APU surface area | 724 (71.3%) | 728 (65.4%) | 1498 (71.2%) | 919 (83.8%) |
| 295 | 2025-07-13 | ENHANCEMENT: Add comprehensive test suites and aliases for AWT classes | 724 (71.3%) | 727 (65.3%) | 1498 (71.2%) | 919 (83.8%) |
| 300 | 2025-07-14 | Updated for 4.57.0 | 724 (71.3%) | 727 (65.3%) | 1498 (71.2%) | 919 (83.8%) |
