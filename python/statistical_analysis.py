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


def shorten_and_fix_class_name(class_name: str) -> str:
    return replace_removed_with_undecorated(removeKeyword(shorten_class_name(class_name)))

def shorten_class_name(class_name: str) -> str:
    return class_name.split(".")[-1].replace("_", " ")

def replace_removed_with_undecorated(class_name: str) -> str:
    return class_name.replace("Removed Decorator", "Undecorated").replace("Commons ", "")

def removeKeyword(class_name: str) -> str:
    return class_name.replace("Jit ", "")

#
def find_common_factors(class_name: str) -> dict[str, bool]:
    factors: dict[str, bool] = defaultdict(bool)
    class_name = shorten_and_fix_class_name(class_name)
    class_name = class_name.lower()

    if "undecorated" in class_name:
        factors["decorated"] = False
    elif "decorated" in class_name:
        factors["decorated"] = True

    if "force inline" in class_name:
        factors["inline_forced"] = True
    else: factors["inline_forced"] = False

    if "disable inline" in class_name:
        factors["inline_disabled"] = True
    else: factors["inline_disabled"] = False

    if "primitive" in class_name:
        factors["primitive"] = True
    else: factors["primitive"] = False

    if "modulusremoved" in class_name:
        factors["modulus"] = True
    else: factors["modulus"] = False

    if "disablejit" in class_name:
        factors["jit_disabled"] = True
    else: factors["jit_disabled"] = False

    if "experimentaljit1" in class_name:
        factors["jit_exper1"] = True
    else: factors["jit_exper1"] = False

    if "layer1" in class_name:
        factors["layer1"] = True
    else: factors["layer1"] = False

    if "layer2" in class_name:
        factors["layer2"] = True
    else: factors["layer2"] = False

    if "layer3" in class_name:
        factors["layer3"] = True
    else: factors["layer3"] = False

    if "layer4" in class_name:
        factors["layer4"] = True
    else: factors["layer4"] = False

    return factors

def abbreviate_class_name(row: pd.Series) -> str:
    to_check = ["decorated", "inline_disabled", "inline_forced", "primitive", "modulus", "jit_disabled", "jit_exper1"]
    parts = []

    #
    for factor in to_check:
        value = row[factor]

        if factor == to_check[0]:
            if value:
                parts.append("Deco")
            else: parts.append("Undeco")

        elif factor == to_check[1]:
            if value:
                parts.append("Disable Inline")

        elif factor == to_check[2]:
            if value:
                parts.append("Force Inline")

        elif factor == to_check[3]:
            if value:
                parts.append("Prim")
            else: parts.append("Autoboxed")

        elif factor == to_check[4]:
            if value:
                parts.append("Mod")
            else: parts.append("No_Mod")

        elif factor == to_check[5]:
            if value:
                parts.append("JIT_Disabled")
            continue

        elif factor == to_check[6]:
            if value:
                parts.append("JIT1")
            continue

        parts.append("-")
    return "".join(parts)

def expand_dataframe_columns(dataframe: pd.DataFrame) -> pd.DataFrame:
    # find common factors from the class name, and expand the dataframe with these columns.
    new_factor_rows = dataframe['class'].apply(find_common_factors).apply(pd.Series)
    dataframe = pd.concat([dataframe, new_factor_rows], axis=1)

    # add the short name to the dataframe as a new column, and then create an abbreviation column, containing: DFI, UDI, DDI, UFI
    dataframe['short_name'] = dataframe['class'].apply(shorten_and_fix_class_name)
    dataframe['abbreviation'] = dataframe.apply(abbreviate_class_name, axis=1)
    return dataframe



# %%
