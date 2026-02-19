# %%
from collections import defaultdict

from models.models import FileDatapoint
from models.parser import parseTimestamp
from models import models
from models.statsHelper import *


def group_timestamp_by_class(timestamp: str) -> dict[str, list[FileDatapoint]]:
    datasetOne: list[models.FileDatapoint] = parseTimestamp(timestamp)

    # group up the datapoints by benchmark class
    groupedDatasetOne: dict[str, list[models.FileDatapoint]] = defaultdict(list)
    for (fileDatapoint) in datasetOne:
        groupedDatasetOne[fileDatapoint.benchmarkInformation.benchmarkClass].append(fileDatapoint)
    return groupedDatasetOne


def create_records(timestamp: str, excludeBy: str, includeBy: str) -> list[dict]:
    records: list[dict] = []

    grouped_dataset: dict[str, list[FileDatapoint]] = group_timestamp_by_class(timestamp)

    for (className, datapoints) in grouped_dataset.items():
        print(f"{className}, : {len(datapoints)}")  # 4 datapoints for each class that was benchmarked.

        for (fileDatapoint) in datapoints:

            if not fileDatapoint.filtered:
                continue

            if not fileDatapoint.isTotal:
                continue

            # print(fileDatapoint.benchmarkInformation.benchmarkName) results in 4 datapoints, which includes only relevant data from the totals.

            filteredDatapoints: FileDatapoint = fileDatapoint
            # if exclude by is empty, skip this step as it will cause all datapoints to be excluded (I believe - I like safety!)
            if excludeBy:
                print(f"Excluding methods containing: {excludeBy}")
                filteredDatapoints: FileDatapoint = fileDatapoint.excludeMethodsBy(excludeBy)

            # due to JIT optimisations, some methods end up with VASTLY different power values,
            # this is because the methods are IN-LINED by JIT,
            # resulting in most of the work being performed in another method.

            filteredDatapoints: FileDatapoint = filteredDatapoints.includeMethodsBy(includeBy)
            methodValuesMap: dict[str, list[float]] = filteredDatapoints.mapOfMethodToPowerValues()

            # methodStatistics: dict[str, list[models.MethodStatistics]] = defaultdict()

            for (method, values) in methodValuesMap.items():
                mean, median, mode = calc_central_tendency(methodValuesMap, method)
                variance = calc_variance(methodValuesMap, method)  # std dev squared
                std_deviation = calc_standard_deviation(methodValuesMap, method)  # variance rooted
                iqr, q1, q3 = calc_quartiles(methodValuesMap, method)
                print(f"Count of items in {method}: {len(values)}")

                records.append({
                    "class": className,
                    "method": method,
                    "mean": mean,
                    "median": median,
                    "mode": mode,
                    "variance": variance,
                    "std_deviation": std_deviation,
                    "iqr": iqr,
                    "q1": q1,
                    "q3": q3,
                    "values": values,
                })
    return records
# %%
