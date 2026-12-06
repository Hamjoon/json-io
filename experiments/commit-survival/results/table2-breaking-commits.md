# Table 2. Breaking and recovering commits

Broken: methods that passed at the previous evaluated commit and do not pass here, with their failure kinds. Recovered: methods that did not pass at the previous evaluated commit and pass here.

| Index | Dev broken | Dev recovered | Ouédraogo broken | Ouédraogo recovered | KTester broken | KTester recovered | TestPilot broken | TestPilot recovered |
|---:|---|---:|---|---:|---|---:|---|---:|
| 1 | 1 (fail: 1) | 0 | 1 (fail: 1) | 0 | 5 (fail: 5) | 0 | 1 (fail: 1) | 0 |
| 2 | 103 (compile-fail: 103) | 1 | 55 (compile-fail: 55) | 1 | 36 (compile-fail: 36) | 0 | 2 (compile-fail: 2) | 0 |
| 3 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 5 | 0 | 0 | 23 (compile-fail: 23) | 0 | 91 (compile-fail: 91) | 0 | 0 | 0 |
| 8 | 0 | 0 | 0 | 0 | 10 (compile-fail: 10) | 0 | 0 | 0 |
| 9 | 7 (compile-fail: 6, fail: 1) | 0 | 20 (compile-fail: 20) | 0 | 43 (compile-fail: 30, fail: 13) | 0 | 10 (compile-fail: 4, fail: 6) | 0 |
| 10 | 10 (compile-fail: 9, fail: 1) | 0 | 0 | 0 | 43 (compile-fail: 42, fail: 1) | 0 | 9 (compile-fail: 8, fail: 1) | 0 |
| 11 | 0 | 1 | 0 | 0 | 0 | 2 | 0 | 0 |
| 12 | 0 | 0 | 1 (fail: 1) | 0 | 10 (compile-fail: 10) | 0 | 0 | 0 |
| 22 | 0 | 0 | 0 | 0 | 16 (compile-fail: 16) | 0 | 3 (compile-fail: 3) | 0 |
| 23 | 33 (compile-fail: 33) | 0 | 8 (compile-fail: 8) | 0 | 2 (fail: 2) | 0 | 4 (compile-fail: 4) | 0 |
| 24 | 0 | 0 | 14 (compile-fail: 14) | 0 | 0 | 0 | 0 | 0 |
| 39 | 55 (compile-fail: 48, fail: 7) | 0 | 54 (compile-fail: 50, fail: 4) | 0 | 148 (compile-fail: 117, fail: 31) | 0 | 77 (compile-fail: 45, fail: 32) | 0 |
| 46 | 3 (compile-fail: 2, fail: 1) | 0 | 1 (fail: 1) | 0 | 0 | 5 | 0 | 0 |
| 47 | 67 (compile-fail: 38, fail: 29) | 0 | 11 (compile-fail: 11) | 1 | 3 (compile-fail: 3) | 0 | 0 | 0 |
| 48 | 13 (fail: 13) | 0 | 84 (compile-fail: 84) | 0 | 26 (compile-fail: 26) | 0 | 14 (compile-fail: 14) | 0 |
| 49 | 0 | 10 | 0 | 0 | 0 | 0 | 0 | 0 |
| 50 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 55 | 0 | 0 | 31 (compile-fail: 31) | 0 | 33 (compile-fail: 32, fail: 1) | 1 | 2 (compile-fail: 1, fail: 1) | 0 |
| 58 | 0 | 0 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 |
| 60 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 61 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| 63 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 65 | 0 | 0 | 0 | 0 | 3 (fail: 3) | 0 | 0 | 0 |
| 66 | 2 (fail: 2) | 0 | 0 | 0 | 52 (compile-fail: 52) | 0 | 1 (fail: 1) | 0 |
| 67 | 0 | 2 | 0 | 0 | 0 | 0 | 0 | 0 |
| 79 | 0 | 0 | 37 (compile-fail: 37) | 0 | 0 | 38 | 0 | 0 |
| 88 | 0 | 0 | 4 (fail: 4) | 0 | 0 | 0 | 0 | 0 |
| 96 | 1 (fail: 1) | 0 | 0 | 0 | 25 (compile-fail: 5, fail: 20) | 0 | 35 (fail: 35) | 5 |
| 98 | 2 (fail: 2) | 0 | 0 | 0 | 0 | 0 | 0 | 2 |
| 102 | 8 (compile-fail: 8) | 0 | 0 | 0 | 31 (compile-fail: 18, fail: 13) | 4 | 14 (compile-fail: 8, fail: 6) | 1 |
| 104 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 2 |
| 106 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
| 110 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 118 | 287 (fail: 287) | 0 | 0 | 0 | 2 (fail: 2) | 0 | 3 (fail: 3) | 0 |
| 119 | 0 | 95 | 0 | 0 | 0 | 0 | 0 | 0 |
| 120 | 0 | 192 | 0 | 0 | 0 | 2 | 0 | 3 |
| 142 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| 143 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 0 |
| 181 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 186 | 0 | 0 | 0 | 0 | 4 (fail: 4) | 0 | 4 (fail: 4) | 0 |
| 193 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 |
| 231 | 0 | 0 | 0 | 0 | 9 (fail: 9) | 0 | 1 (fail: 1) | 0 |
| 233 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 9 | 0 | 1 |
| 234 | 0 | 0 | 0 | 0 | 9 (fail: 9) | 1 | 1 (fail: 1) | 0 |
| 235 | 0 | 0 | 0 | 0 | 9 (compile-fail: 6, fail: 3) | 1 | 0 | 0 |
| 240 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 3 | 0 | 0 |
| 252 | 0 | 0 | 0 | 0 | 4 (fail: 4) | 0 | 0 | 0 |
| 267 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 1 (fail: 1) | 0 |
| 280 | 0 | 0 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 |
| 286 | 0 | 0 | 0 | 0 | 3 (fail: 3) | 0 | 1 (fail: 1) | 0 |
| 287 | 0 | 0 | 7 (fail: 7) | 0 | 2 (fail: 2) | 0 | 3 (fail: 3) | 0 |
| 289 | 0 | 0 | 35 (fail: 35) | 0 | 26 (fail: 26) | 4 | 4 (fail: 4) | 6 |
| 290 | 0 | 0 | 2 (fail: 2) | 0 | 19 (fail: 19) | 0 | 7 (fail: 7) | 0 |
| 291 | 0 | 0 | 0 | 0 | 0 | 3 | 0 | 1 |
| 292 | 0 | 0 | 1 (fail: 1) | 0 | 9 (fail: 9) | 0 | 1 (fail: 1) | 0 |
| 293 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| 295 | 0 | 0 | 1 (fail: 1) | 0 | 0 | 0 | 0 | 0 |
