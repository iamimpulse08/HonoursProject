from enum import Enum, StrEnum
class TypeOfData(StrEnum):
    RUNTIME = "runtime"
    TOTAL = "total"
    FILTERED = "filtered"
    UNFILTERED = "unfiltered"


class AvailableDatasetFileNames(StrEnum):
    ALL_TOTAL_METHODS = "all-total-methods"
    ALL_RUNTIME_METHODS = "all-runtime-methods"
    FILTERED_TOTAL_METHODS = "filtered-total-methods"
    FILTERED_RUNTIME_METHODS = "filtered-runtime-methods"

class AvailableBenchmarkTimestamps(StrEnum):
    overnight_GC_analysis = "2026-02-11-06-54-51"

class BenchmarkInformation:
    # information gathered through parameters file, and the JMH results.
    timestamp: str
    benchmarkName: str
    resultLocation: str

    forks: int
    warmupIterations: int
    measurementIterations: int
    datasetSize: int
    jitEnabled: bool
    warmupTime: float
    measurementTime: float
    mode: str
    operationsPerInvocation: float
    durationSeconds: float

    def __init__(self, timestamp: str, name: str):
        self.timestamp = timestamp
        self.benchmarkName = name
        self.resultLocation = "results/aggregator/" + timestamp + "/"

    def update(self, forks: int,
                                warmupIterations: int,
                                measurementIterations: int,
                                datasetSize: int,
                                jitEnabled: bool,
                                warmupTime: float,
                                measurementTime: float,
                                mode: str):
        self.forks = forks
        self.warmupIterations = warmupIterations
        self.measurementIterations = measurementIterations
        self.datasetSize = datasetSize
        self.jitEnabled = jitEnabled
        self.warmupTime = warmupTime
        self.measurementTime = measurementTime
        self.mode = mode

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
    typeOfData: TypeOfData
    def __init__(self, allDataFromFile: list[JoularJXResult],
                 timestamp: str,
                 benchmarkName: str,
                 typeOfData: TypeOfData):
        self.allDataFromFile = allDataFromFile
        self.timestamp = timestamp
        self.benchmarkName = benchmarkName
        self.typeOfData = typeOfData



# This class will hold a set of datasets to test, which includes a file of "FileDatapoint" these can be *anything*
# Essentially, you filter the data by type by accessing FileDatapoints typeOfData str.
class ClassBenchmarkDataset:
    benchmarkDatasets: list[FileDatapoint]

    def __init__(self, datasets: list[FileDatapoint]):
        self.benchmarkDatasets = datasets

    def add(self, dataset: FileDatapoint):
        self.benchmarkDatasets.append(dataset)