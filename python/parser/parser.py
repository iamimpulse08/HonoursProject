import csv
import os
from collections import defaultdict

from models import models
from models.models import JoularJXResult, FileDatapoint, BenchmarkInformation

def parseJoularJXCSV(root: str, file: str) -> list[models.JoularJXResult]:
    with open(os.path.join(root, file), 'r', newline='') as csvfile:
        reader = csv.reader(csvfile)
        next(reader) # skip headers

        rows = []

        for row in reader:
            result = models.JoularJXResult(row[0], int(row[1]), int(row[2]), float(row[3]), int(row[4]), int(row[5]))
            rows.append(result)
        # data, timestamp, benchmarkName, typeOfData
    return rows

def mapMethodNamesToValues(fileDatapoint: models.FileDatapoint) -> dict[str, list[float]]:

    methodValuesMap: dict[str, list[float]] = defaultdict(list)

    result: JoularJXResult
    for result in fileDatapoint.allDataFromFile:
        method = result.methodName
        value = result.powerValue
        methodValuesMap[method].append(value)

    return methodValuesMap

def parseTimestamp(timestamp: str) -> list[models.FileDatapoint]:

    allDatapoints: list[models.FileDatapoint] = []

    for (root, dirs, files) in os.walk("../results/aggregator/" + timestamp):
        for (file) in files:

            if not (root == "../results/aggregator/" + timestamp):
                continue  # don't care about any files outside the root directory for now.

            # contains 3 parts, the timestamp, name of the benchmark conducted, and the type of data within the CSV.
            splitFilename = file.split("_")

            # gather benchmark information from the parameters file.
            # need the class name e.g. "Commons-Removed-Decorator-next-simpleOps-No-Integer-Reassign"
            className = splitFilename[1]


            # find the associated parameters file for this benchmark based on the class name, and then parse this file.
            associatedParametersFile: str = find_associated_parameters(root, className)
            benchmarkInformation: models.BenchmarkInformation = parse_benchmark_csv(associatedParametersFile, className)

            JoularJXResults: list[JoularJXResult] = parseJoularJXCSV(root, file) # all results from the file.
            # check what type of data is being parsed.
            typeOfData: str = splitFilename[2]

            isTotal: bool = False
            isFiltered: bool = False
            if "total" in typeOfData:
                isTotal = True

            if "filtered" in typeOfData:
                isFiltered = True


            fileDatapoint: models.FileDatapoint = models.FileDatapoint(JoularJXResults, timestamp, benchmarkInformation)
            fileDatapoint.setTotal(isTotal)
            fileDatapoint.setFiltered(isFiltered)

            allDatapoints.append(fileDatapoint)

    print("Gathered all datapoints for timestamp: " + timestamp + ". Found " + str(len(allDatapoints)) + " datapoints.")
    return allDatapoints


def find_associated_parameters(root: str, className: str) -> str:
    root = os.path.join(root, "JMH-Results")
    for (dirpath, dirnames, filenames) in os.walk(root):
        for file in filenames:

            splitFilename = file.split("_")

            if className in splitFilename[1]:
                splitFilename = file.split("_")

                if "parameters" in splitFilename[2]:
                    return os.path.join(dirpath, file)
    raise Exception("No parameters file found for benchmark class: " + className + " in " + root)

def parse_benchmark_csv(file: str, className: str) -> BenchmarkInformation | None:

    csvReader = csv.reader(open(file))
    csvReader.__next__() # skip headers

    for row in csvReader:
        benchmarkClass: str = row[0]
        benchmarkDesc: str = row[1]
        benchmarkName: str = row[2]
        datasetName: str = row[3]
        datasetSize: int = int(row[4])
        forks: int = int(row[5])
        jitEnabled: bool = bool(row[6])
        subTimestamp: str = row[7]
        jvmArgs: str = row[8]
        # mean runtime needs to be calculated, not parsed.
        iterations: int = int(row[10])
        measurementTime: int = int(row[11])
        mode: str = row[12]
        operationsPerInvocation = int(row[13])

        # overall runtime needs to be calculated, not parsed.
        # the score needs to be calculated, not parsed.
        threads: int = int(row[16])
        timeUnit: str = row[17]
        timestamp = row[18]
        warmupIterations: int = int(row[19])
        warmupPerformed: bool = bool(row[20])
        warmupTime: int = int(row[21])

            # pass name and timestamp to BenchmarkInformation class
        benchmarkInformation: BenchmarkInformation = BenchmarkInformation(timestamp, className)
        benchmarkInformation.update(benchmarkClass,
                                    benchmarkDesc,
                                    benchmarkName,
                                    datasetName,
                                    datasetSize,
                                    forks,
                                    jitEnabled,
                                    subTimestamp,
                                    jvmArgs,
                                    iterations,
                                    measurementTime,
                                    mode,
                                    operationsPerInvocation,
                                    threads,
                                    timeUnit,
                                    warmupIterations,
                                    warmupPerformed,
                                    warmupTime)

        return benchmarkInformation
    raise Exception("No benchmark information found for file: " + file)