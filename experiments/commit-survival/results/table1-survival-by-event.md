# Table 1. Survival by event

| Index | Date | Subject | Dev | TestPilot |
|---:|---|---|---:|---:|
| 0 | 2024-10-13 | t = 4.30.0 | 1015 (100.0%) | 1097 (100.0%) |
| 1 | 2024-10-17 | - Updated to use ClassUtilities.classLoader(clazz.class) to be to choose the json-io module class loader. | 1015 (100.0%) | 1096 (99.9%) |
| 2 | 2024-10-17 | Simplifying array processing in json-io | 912 (89.9%) | 1094 (99.7%) |
| 9 | 2024-11-10 | @items, @keys, and @enum are no longer placed into the jsonStore - these are explicit fields on JsonObject now. | 905 (89.2%) | 1084 (98.8%) |
| 10 | 2024-11-11 | JsonObject improvements | 895 (88.2%) | 1075 (98.0%) |
| 22 | 2024-11-24 | - Write complex enums without the annonymous class name, but find the appropriate parent enough, because the annonymous class name .getClass().isEnum() is false. | 895 (88.2%) | 1072 (97.7%) |
| 23 | 2024-11-24 | Removed Optional from getClassIfEnum() | 862 (84.9%) | 1068 (97.4%) |
| 39 | 2025-01-14 | Simplified factory classes. | 807 (79.5%) | 991 (90.3%) |
| 46 | 2025-01-21 |   * New custom `ClassFactory` classes are easier to write:     * See [examples](user-guide.md#classfactory-and-customwriter-examples)   * `ByteBuffer` and `CharBuffer` now natively supported.   * `CompactMap` supported added via `CompactMapFactory` and `CompactMapWriter`.   * `Sealable*` tests moved from `java-util` to `json-io` (and so have the `Sealable*` classes). | 804 (79.2%) | 991 (90.3%) |
| 47 | 2025-02-01 | Time and Date classes compressed down to single String field | 737 (72.6%) | 991 (90.3%) |
| 48 | 2025-02-03 | - All older Java date-time and newer temporal classes output in single String in Map format - Formatters default to more industry standard formats - Many new test cases added | 724 (71.3%) | 977 (89.1%) |
| 55 | 2025-02-11 | Replaced hintType (Class) with fullType (Type) in JsonValue. Now the full Generic information is kept | 724 (71.3%) | 975 (88.9%) |
| 58 | 2025-02-12 | Migrating Class to Type | 724 (71.3%) | 974 (88.8%) |
| 66 | 2025-02-16 | 2 failing tests related to CompactMap - It is not locating the CustomReader for it. | 722 (71.1%) | 973 (88.7%) |
| 96 | 2025-03-06 | - updated to 4.50.0 - consuming java-util 3.1.1 | 721 (71.0%) | 938 (85.5%) |
| 98 | 2025-03-09 | - Improved CompactMap and CompactSet JSON format. - Added many new tests. | 719 (70.8%) | 938 (85.5%) |
| 102 | 2025-03-24 | - removed unused ClassFactories. - added ability to specify notCustmoRead/Written classes in notCustomRead.txt and notCustomWritten.txt | 711 (70.0%) | 924 (84.2%) |
| 118 | 2025-06-18 | Merge pull request #316 from jdereg/codex/check-if-gettype/settype-called-during-parsing | 435 (42.9%) | 921 (84.0%) |
| 142 | 2025-06-18 | Merge pull request #339 from jdereg/codex/fix-test-failure-for-getuniquefieldname | 434 (42.8%) | 921 (84.0%) |
| 186 | 2025-06-19 | fixesfixes | 434 (42.8%) | 919 (83.8%) |
| 231 | 2025-06-21 | using new java-util 3.5.0 | 434 (42.8%) | 918 (83.7%) |
| 267 | 2025-06-26 | Optimize putAll() with bulk operations and hash invalidation optimization | 434 (42.8%) | 917 (83.6%) |
| 286 | 2025-06-28 | minor changes | 434 (42.8%) | 916 (83.5%) |
| 287 | 2025-06-28 | Fix critical security vulnerabilities in type casting and validation | 434 (42.8%) | 913 (83.2%) |
| 289 | 2025-06-29 | Security: Add permanent security limits for ReadOptions | 434 (42.8%) | 909 (82.9%) |
| 290 | 2025-06-29 | added configuration for all security settings, removed hard-coded constants, all readOption/writeOptions have their global "addPermanent" versions. | 434 (42.8%) | 902 (82.2%) |
| 300 | 2025-07-14 | Updated for 4.57.0 | 434 (42.8%) | 902 (82.2%) |
