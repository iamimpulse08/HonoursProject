# %%
from collections import defaultdict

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
# %%
