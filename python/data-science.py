# %%
from collections import defaultdict
from dataclasses import dataclass

import pandas as pd
import os
import csv
import statistics

timestamp = "2026-02-06-02-52-08"

# benchmark names
decoratedName = "UNMODIFIABLE-ORDERED-MAP-DECORATOR"
removedDecoratorName = "UNMODIFIABLE-ORDERED-MAP-REMOVED-DECORATOR"

# benchmark data types
allTotalMethods = "all-total-methods"
allRuntimeMethods = "all-runtime-methods"
filteredTotalMethods = "filtered-total-methods"
filteredRuntimeMethods = "filtered-runtime-methods"


@dataclass
class Result:
    methodName: str
    parentProcessID: int
    parentTimestampMillis: int
    powerValue: float
    processID: int
    timestampMillis: int

@dataclass
class FileDatapoint:
    allDataFromFile: list[Result]
    timestamp: str
    benchmarkName: str
    typeOfData: str

@dataclass
class BenchmarkData:
    methodMappedToValues: dict[str, list[float]]
    fileDatapoint: FileDatapoint


@dataclass
class BenchmarkTypeDatapoint:
    timestamp: str
    benchmarkName: str
    allRuntimeMethods: BenchmarkData
    allTotalMethods: BenchmarkData
    filteredRuntimeMethods: BenchmarkData
    filteredTotalMethods: BenchmarkData

def retrieveDatapointsFromFile(root: str, file: str, splitFilename: list[str]) -> FileDatapoint:
    with open(os.path.join(root, file), 'r', newline='') as csvfile:
        csvreader = csv.reader(csvfile)
        next(csvreader) # skip headers

        rows = []
        for row in csvreader:
            result = Result(row[0], int(row[1]), int(row[2]), float(row[3]), int(row[4]), int(row[5]))
            rows.append(result)

    # data, timestamp, benchmarkName, typeOfData
    return FileDatapoint(rows, splitFilename[0], splitFilename[1], splitFilename[2].split(".")[0])

def mapMethodNamesToValues(fileDatapoint: FileDatapoint) -> dict[str, list[float]]:

    allTotalMethodsMappedToValues: dict[str, list[float]] = defaultdict(list)

    for (result) in fileDatapoint.allDataFromFile:
        methodName = result.methodName
        powerValue = result.powerValue
        allTotalMethodsMappedToValues[methodName].append(powerValue)

    return allTotalMethodsMappedToValues

def retrieveBenchmarkDatapoint(datapoints: list[FileDatapoint], benchmarkName: str) -> BenchmarkTypeDatapoint:

    filteredRuntimeMethodsDatapoint = None
    filteredTotalMethodsDatapoint = None
    allRuntimeMethodsDatapoint = None
    allTotalMethodsDatapoint = None

    for (datapoint) in datapoints:
        type = datapoint.typeOfData

        if type == filteredRuntimeMethods:
            filteredRuntimeMethodsDatapoint = BenchmarkData(mapMethodNamesToValues(datapoint), datapoint)

        elif type == filteredTotalMethods:
            filteredTotalMethodsDatapoint = BenchmarkData(mapMethodNamesToValues(datapoint), datapoint)

        elif type == allRuntimeMethods:
            allRuntimeMethodsDatapoint = BenchmarkData(mapMethodNamesToValues(datapoint), datapoint)

        elif type == allTotalMethods:
            allTotalMethodsDatapoint = BenchmarkData(mapMethodNamesToValues(datapoint), datapoint)

    if None in [filteredRuntimeMethodsDatapoint, filteredTotalMethodsDatapoint, allRuntimeMethodsDatapoint, allTotalMethodsDatapoint]:
        raise Exception("Missing datapoint for benchmark: " + benchmarkName)

    return BenchmarkTypeDatapoint(timestamp, benchmarkName, allRuntimeMethodsDatapoint, allTotalMethodsDatapoint, filteredRuntimeMethodsDatapoint, filteredTotalMethodsDatapoint)
# %%
allResults = []

decoratedDatapoints: list[FileDatapoint] = []
removedDecoratorDatapoints: list[FileDatapoint] = []

for (root, dirs, files) in os.walk("../results/aggregator/" + timestamp):
    if not (root == "../results/aggregator/" + timestamp):
        continue # dont care about any files outside the root directory for now.

    for (file) in files:
        splitFilename = file.split("_") # contains 3 parts, the timestamp, name of the benchmark conducted, and the type of data within the CSV.
        fileName = splitFilename[1]

        if (fileName == decoratedName):
            decoratedDatapoints.append(retrieveDatapointsFromFile(root, file, splitFilename))
        elif (fileName == removedDecoratorName):
            removedDecoratorDatapoints.append(retrieveDatapointsFromFile(root, file, splitFilename))

# %%
def getMeanPowerDataForMethod(values: list[float]) -> float:
    return statistics.mean(values)

def getAllMeanPowerData(BenchmarkTypeDatapoint: BenchmarkTypeDatapoint) -> dict[str, float]:
    allMeanPowerData = {}
    for (benchmarkName, benchmarkData) in BenchmarkTypeDatapoint.__dict__.items():

        if benchmarkName == "timestamp": continue
        if benchmarkName == "benchmarkName": continue

        for (methodName, values) in benchmarkData.methodMappedToValues.items():
            allMeanPowerData[methodName] = getMeanPowerDataForMethod(values)
    return allMeanPowerData
# %%
# creates a BenchmarkTypeDatapoint for each benchmark, which has Method names mapped to their power values, alongside raw data.
filteredDecoratorDatapoint = retrieveBenchmarkDatapoint(decoratedDatapoints, decoratedName)
filteredRemovedDecoratorDatapoint = retrieveBenchmarkDatapoint(removedDecoratorDatapoints, removedDecoratorName)

#print(getAllMeanPowerData(filteredDecoratorDatapoint))
print(getAllMeanPowerData(filteredRemovedDecoratorDatapoint))