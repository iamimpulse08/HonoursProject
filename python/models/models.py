from collections import defaultdict
from enum import Enum, StrEnum
import re

class AvailableBenchmarkTimestamps(StrEnum):
    overnight_GC_analysis = "2026-02-11-06-54-51"

class BenchmarkInformation:
    # information gathered through parameters file, and the JMH results.

    # passed from file information.
    timestamp: str
    benchmarkName: str
    resultLocation: str

    # passed from the parameters file.
    benchmarkClass: str
    benchmarkDescription: str
    benchmarkName: str
    datasetSize: int
    forks: int
    jitEnabled: bool
    measurementIterations: int
    measurementTime: float
    warmupIterations: int
    mode: str
    operationsPerInvocation: float
    durationSeconds: float
    threadCount: int
    timeUnit: str
    warmupTime: float
    warmupPerformed: bool

    jvmArgs: str
    subTimestamp: str
    datasetName: str


    def __init__(self, timestamp: str, name: str):
        self.timestamp = timestamp
        self.benchmarkName = name
        self.resultLocation = "results/aggregator/" + timestamp + "/"

    def update(self,
               className: str,
               benchmarkDescription: str,
               benchmarkName: str,
               datasetName: str,
               datasetSize: int,
               forks: int,
               jitEnabled: bool,
               subTimestamp: str,
               jvmArgs: str,
               iterations: int,
               measurementTime: float,
               mode: str,
               operationsPerInvocation: float,
               threads: int,
               timeUnit: str,
               warmupIterations: int,
               warmupPerformed: bool,
               warmupTime: float):
        self.benchmarkClass = className
        self.benchmarkDescription = benchmarkDescription
        self.benchmarkName = benchmarkName
        self.datasetName = datasetName
        self.datasetSize = datasetSize
        self.forks = forks
        self.jitEnabled = jitEnabled
        self.measurementIterations = iterations
        self.measurementTime = measurementTime
        self.mode = mode
        self.operationsPerInvocation = operationsPerInvocation
        self.threadCount = threads
        self.timeUnit = timeUnit
        self.warmupIterations = warmupIterations
        self.warmupPerformed = warmupPerformed
        self.warmupTime = warmupTime

        # less useful operations
        self.subTimestamp = subTimestamp
        self.jvmArgs = jvmArgs


    def setDuration(self, durationSeconds: float):
        self.durationSeconds = durationSeconds

class JoularJXResult:
    methodName: str
    parentProcessId: int
    parentTimestampMillis: int
    powerValue: float
    processId: int
    timestampMillis: int

    def __init__(self, methodName: str,
                 parentProcessId: int,
                 parentTimestampMillis: int,
                 powerValue: float,
                 processId: int,
                 timestampMillis: int):
        self.methodName = methodName
        self.parentProcessId = parentProcessId
        self.parentTimestampMillis = parentTimestampMillis
        self.powerValue = powerValue
        self.processId = processId
        self.timestampMillis = timestampMillis

class FileDatapoint:
    # each benchmark information
    benchmarkInformation: BenchmarkInformation
    timestamp: str # holds when this dataset was recorded.

    allDataFromFile: list[JoularJXResult]
    filtered: bool
    isTotal: bool
    def __init__(self,
                 allDataFromFile: list[JoularJXResult],
                 timestamp: str,
                 benchmarkInformation: BenchmarkInformation):
        self.allDataFromFile = allDataFromFile
        self.timestamp = timestamp
        self.benchmarkInformation = benchmarkInformation

    def __int__(self,
                allDataFromFile: list[JoularJXResult],
                timestamp: str,
                benchmarkInformation: BenchmarkInformation,
                filtered: bool,
                isTotal: bool):
        self.allDataFromFile = allDataFromFile
        self.timestamp = timestamp
        self.benchmarkInformation = benchmarkInformation
        self.filtered = filtered
        self.isTotal = isTotal

    def setFiltered(self, filtered: bool):
        self.filtered = filtered

    def setTotal(self, total: bool):
        self.isTotal = total

    def excludeMethodsBy(self, filterString: str) -> 'FileDatapoint' :
        # filter the data by excluding any methods that contain filterString
        filteredData = list(filter(lambda x: filterString not in x.methodName, self.allDataFromFile))

        return self.__constructNewSelf(filteredData)

    def includeMethodsBy(self, filterString: str) -> 'FileDatapoint':
        # filter the data by only including methods that contain filterString
        filteredData = list(filter(lambda x: filterString in x.methodName, self.allDataFromFile))

        return self.__constructNewSelf(filteredData)

    def include_methods_by_list(self, filterStrings: list[str]) -> 'FileDatapoint':
        filtered_dataset = []
        for filterString in filterStrings:
            filtered_dataset.extend(self.includeMethodsBy(filterString).allDataFromFile)
        return self.__constructNewSelf(filtered_dataset)

    def exclude_methods_by_list(self, filterStrings: list[str]) -> 'FileDatapoint':
        filtered_dataset = []
        for filterString in filterStrings:
            filtered_dataset.extend(self.excludeMethodsBy(filterString).allDataFromFile)
        return self.__constructNewSelf(filtered_dataset)


    def powerValues(self) -> list[float]:
        return list(map(lambda x: x.powerValue, self.allDataFromFile))

    def __constructNewSelf(self, newAllDataFromFile: list[JoularJXResult] ):
        newDatapoint = FileDatapoint(newAllDataFromFile, self.timestamp, self.benchmarkInformation)
        newDatapoint.setFiltered(self.filtered)
        newDatapoint.setTotal(self.isTotal)
        return newDatapoint

    def appendWith(self , other: 'FileDatapoint'):
        self.allDataFromFile.extend(other.allDataFromFile)

    # reduce the number of calculations performed on the object by calculating only when required.
    methodValuesMap: dict[str, list[float]] = None
    def mapOfMethodToPowerValues(self) -> dict[str, list[float]]:
        if self.methodValuesMap is None:
            methodValuesMap: dict[str, list[float]] = defaultdict(list)
            result: JoularJXResult

            for result in self.allDataFromFile:
                method = result.methodName.split(".").pop()

                # match only alphanumeric characters, so this effectively excludes any method with "_", "<>", etc
                # this gives us a list of "getEntry", "hash", "putAll", "put", etc. (in the case of apache commons
                if not re.match(r'^[a-zA-Z]+$', method):
                    continue

                value = result.powerValue

                if value == 0:
                    continue

                methodValuesMap[method].append(value)

            tempMap: dict[str, list[float]] = defaultdict(list)
            # remove any method that only holds one value, as they provide no value.
            for key, value in methodValuesMap.items():
                if len(value) > 1:
                    tempMap.update({key: value})

            self.methodValuesMap = tempMap
            return tempMap

        # if we've already calculated the map, return it.
        return self.methodValuesMap

# class MethodStatistics:
#     method: str
#     className: str
#     FileDatapoint: FileDatapoint # associated original datapoints.
#
#     # the original datapoints.
#     powerValues: list[float]
#
#     # the stats associated with the method.
#     mean: float
#     median: float
#     mode: float
#     variance: float
#     std_deviation: float
#     iqr: float
#     q1: float
#     q3: float
#
#     def __init__(self,
#                  method: str,
#                  FileDatapoint: FileDatapoint,
#                  powerValues: list[float],
#                  mean: float,
#                  median: float,
#                  mode: float,
#                  variance: float,
#                  std_deviation: float,
#                  iqr: float,
#                  q1: float,
#                  q3: float):
#         self.method = method
#         self.FileDatapoint = FileDatapoint
#         self.powerValues = powerValues
#         self.mean = mean
#         self.median = median
#         self.mode = mode
#         self.variance = variance
#         self.std_deviation = std_deviation
#         self.iqr = iqr
#         self.q1 = q1
#         self.q3 = q3
#
#     def __eq__(self, other):
#         return (self.method
#                 == other.method and
#                 self.FileDatapoint.benchmarkInformation.benchmarkClass
#                 == other.FileDatapoint.benchmarkInformation.benchmarkClass)

# This class will hold a set of datasets to test, which includes a file of "FileDatapoint" these can be *anything*
# Essentially, you filter the data by type by accessing FileDatapoints typeOfData str.
class ClassBenchmarkDataset:
    benchmarkDatasets: list[FileDatapoint]

    def __init__(self, datasets: list[FileDatapoint]):
        self.benchmarkDatasets = datasets

    def add(self, dataset: FileDatapoint):
        self.benchmarkDatasets.append(dataset)