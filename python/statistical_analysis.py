# %%
from collections import defaultdict

import pandas as pd

from models.models import FileDatapoint
from models.parser import parseTimestamp
from models import models
from models.statsHelper import *


def group_timestamp_by_class(timestamp: str) -> dict[str, list[FileDatapoint]]:
    dataset: list[models.FileDatapoint] = parseTimestamp(timestamp)

    # group up the datapoints by benchmark class
    grouped_dataset: dict[str, list[models.FileDatapoint]] = defaultdict(list)
    for (fileDatapoint) in dataset:
        grouped_dataset[fileDatapoint.benchmarkInformation.benchmarkClass].append(fileDatapoint)
    return grouped_dataset


def create_filtered_datapoints(timestamp: str) -> list[FileDatapoint]:
    grouped_dataset: dict[str, list[FileDatapoint]] = group_timestamp_by_class(timestamp)

    filtered_dataset: list[FileDatapoint] = []

    for (className, datapoints) in grouped_dataset.items():
        print(f"{className}, : {len(datapoints)}")  # 4 datapoints for each class that was benchmarked.

        for (fileDatapoint) in datapoints:

            if not fileDatapoint.filtered:
                continue

            if not fileDatapoint.isTotal:
                continue

            filtered_dataset.append(fileDatapoint)
    return filtered_dataset

def filter_datapoints_by_method(filteredDatapoints: list[FileDatapoint], filterString: list[str]):

    datapoints: list[FileDatapoint] = []
    for datapoint in filteredDatapoints:
        datapoints.append(datapoint.include_methods_by_list(filterString))
    return datapoints

def exclude_datapoints_by_method(filteredDatapoints: list[FileDatapoint], filterString: list[str]):
    datapoints: list[FileDatapoint] = []
    for datapoint in filteredDatapoints:
        datapoints.append(datapoint.exclude_methods_by_list(filterString))
    return datapoints

# takes a list of datapoints grouped by class, and returns a list of dictionaries representing the records to be inserted into the database.
def create_joularjx_records(filteredDatapoints: list[FileDatapoint]):
    records: list[dict] = []

    for datapoints in filteredDatapoints:

        methodValuesMap: dict[str, list[float]] = datapoints.mapOfMethodToPowerValues()
        benchmarkInfo: models.BenchmarkInformation = datapoints.benchmarkInformation

        for (method, values) in methodValuesMap.items():
            for (_, value) in enumerate(values):
                records.append({
                    # benchmark information
                    "class": benchmarkInfo.benchmarkClass,
                    "datasetSize": benchmarkInfo.datasetSize,
                    "forks": benchmarkInfo.forks,
                    "threads": benchmarkInfo.threadCount,
                    "operationsPerInvocation": benchmarkInfo.operationsPerInvocation,
                    "warmupPerformed": benchmarkInfo.warmupPerformed,
                    "warmupTime": benchmarkInfo.warmupTime,
                    "warmupIterations": benchmarkInfo.warmupIterations,
                    # joularjx information
                    "method": method,
                    "value": value,
                })
    return records

def create_jmh_records(filteredDatapoints: list[FileDatapoint]):
    records: list[dict] = []
    for datapoints in filteredDatapoints:


        jmhResult = datapoints.jmh_results
        for jmhResult in jmhResult:
            records.append({
                "class": jmhResult.className,
                "start-time": jmhResult.methodStartTime,
                "end-time": jmhResult.methodEndTime,
                "method": jmhResult.method,
                "score": jmhResult.operationScore,
                "duration": jmhResult.methodDurationMillis,
            })
    return records


def shorten_class_name(class_name: str) -> str:
    # split first
    short_name = split_class_name(class_name)

    # simplify the name to undecorated and remove commons from the name.
    if "Removed Decorator" in short_name:
        short_name = short_name.replace("Removed Decorator", "Undecorated").replace("Commons ", "")

    # remove jit from the name, which was used to determine whether to disable jit.
    if "Jit" in short_name:
        short_name = short_name.replace("Jit ", "")
    return short_name

def split_class_name(class_name: str) -> str:
    return class_name.split(".")[-1].replace("_", " ")

_FACTOR_NAME_PATTERNS: dict[str, list[str]] = {
    "inline_forced": ["force inline"],
    "inline_disabled": ["disable inline"],
    "decorated": ["decorated"],
    "primitive": ["primitive"],
    "modulus": ["modulusremoved"],
    "jit_disabled": ["disablejit"],
    "jit_exper1": ["experimentaljit1"],
    "layer1": ["layer1", "decoration"],
    "layer2": ["layer2"],
    "layer3": ["layer3"],
    "layer4": ["4layer", "layer4"],
    "direct_access": ["directfieldaccess", "directaccess"],
    "no_super_class": ["nosuperclass"],
    "concrete_typed": ["concretetyped"],
    "apache": ["apache"]
}

_EXCLUDE_THESE_PATTERNS_FROM_DECORATION: list[str] = [
    "commons decorated primitive modulusremoved layer"
]

def get_all_factors() -> list[str]:
    return list(_FACTOR_NAME_PATTERNS.keys())

def find_common_factors(class_name: str) -> dict[str, bool]:
    class_name = shorten_class_name(class_name)
    class_name = class_name.lower()

    factors = {
        factor: any(match in class_name for match in name_patterns)
        for factor, name_patterns in _FACTOR_NAME_PATTERNS.items()
    }

    # will do a single pass and just refactor this data as a new dataframe or something like that maybe?
    if any(match in class_name for match in _EXCLUDE_THESE_PATTERNS_FROM_DECORATION):
        # exclude the layers because they're labeled incorrectly. Alternatively, just exclude and recapture with a different name..
        factors["decorated"] = False

    return factors

def reworked_dataframe_column_expansion(df: pd.DataFrame) -> pd.DataFrame:
    unique_classes = df["class"].unique()

    rows = []
    for class_name in unique_classes:
        row = {'class': class_name, 'short_name': shorten_class_name(class_name)}
        row.update(find_common_factors(class_name))
        rows.append(row)

    lookup = pd.DataFrame(rows)

    # more efficient than the original apply function per row that I was using within the notebook.
    return df.merge(lookup, on='class', how='left')

def mann_whitney_u(method_one, method_two, alternative_hypothesis) -> tuple:
    # Mann-Whitney U test is used because there are no paired measurement in any way.
    return stats.mannwhitneyu(method_one, method_two, alternative=alternative_hypothesis, method="auto")


def get_method(df: pd.DataFrame, method: str, class_name: str, column: str) -> pd.Series:
    # returns the "column" which can be energy, duration or score for the given method and class "short name" attribute
    result = df[(df["method"] == method) & (df["short_name"] == class_name)][column]

    if result.empty:
        raise ValueError(f"No data found for method: {method} and class: {class_name}")

    return result

def compute_rank_biserial_correlation(u_statistic: float, size_cls1: int, size_cls2: int) -> float:
    # biserial rank correlation on the Mann-Whitney U test.
    # the return value ranges from -1 to 1, where 0.1 to 0.3 = small effect, 0.3-0.5 = medium effect and > 0.5 = large effect which can be: (neg/pos), with positive meaning cls2 is larger than cls1, vice versa.
    return 1 - (2 * u_statistic) / (size_cls1 * size_cls2)



# %%
