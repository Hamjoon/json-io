# json-io-testpilot-all-classes-commit-survival

<!-- survival-report:start -->

## Experiment results

Denominators: dev: 1015, testpilot: 1097.

Final survivors: dev: 434, testpilot: 902.

[Survival](results/table1-survival-by-event.md) · [Changed-line coverage](results/table3-changed-line-coverage.md) · [Consistency](results/consistency.md) · [Figure](results/figure1-survival-by-commit.svg)

dev: excluded after control at t: 15; denominator used: 1015

testpilot: excluded after control at t: 0; denominator used: 1097

Batch execution measures production line coverage. Flaky and environment reruns are ignored for batch measurements.

<!-- survival-report:end -->

## Run notes

- Generator: TestPilot only (native reimplementation in test-survival), 2 completions per prompt. Developer tests are the comparison group.
- Developer results were imported from the 2026-11 week-3 all-classes run on the same anchor and commit range, not re-run.
- This run was executed in `.local/work/tp-all-classes/commit-survival`, so paths recorded in `experiment.yaml` and in run records point there. Only the allow-listed files were copied into `experiments/` for publication.
