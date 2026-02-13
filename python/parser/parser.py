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


def parseTimestamp (timestamp: str) -> list[models.FileDatapoint]:

    datapoints: list[models.FileDatapoint] = []

    # parse JMH-Results directory first, as it holds information about the benchmarks conducted.
    benchmarkParameters: list[models.BenchmarkInformation] = parseJMHParameters("../results/aggregator/", timestamp)
    print(f"Parsed {len(benchmarkParameters)} benchmark parameters.")

    fileDatapoint: models.FileDatapoint = models.FileDatapoint(parseJoularJXCSV(root, file), timestamp, benchmarkInformation)
    datapoints.append(fileDatapoint)

    return datapoints

def parseJoularJXAggregates (timestamp: str) -> None:

    for (root, dirs, files) in os.walk("../results/aggregator/" + timestamp):
        if not (root == "../results/aggregator/" + timestamp):
            continue  # don't care about any files outside the root directory for now.

        for (file) in files:
            splitFilename = file.split(
                "_")  # contains 3 parts, the timestamp, name of the benchmark conducted, and the type of data within the CSV.

            # gather benchmark information from the parameters file.
            # need the class name e.g. "Commons-Removed-Decorator-next-simpleOps-No-Integer-Reassign"
            benchmarkName = splitFilename[1]
            typeOfData: str = splitFilename[2]

            benchmarkInformation: models.BenchmarkInformation

            csvReader = csv.reader(open(os.path.join(root, file)))
            headers = next(csvReader) # skip headers
            print(headers)


            for row in csvReader:
                pass
            # check what type of data is being parsed.

            isTotal: bool = False
            isFiltered: bool = False
            if "total" in typeOfData:
                istotal = True

            if "filtered" in typeOfData:
                isFiltered = True


def parseJMHParameters(root: str, timestamp: str) -> list[models.BenchmarkInformation]:
    # root is the timestamp, or the directory containing the JMH-Results folder.
    root = os.path.join(root, timestamp, "JMH-Results")

    informationList: list[models.BenchmarkInformation] = []

    for (root, dirs, files) in os.walk(root):

        for (file) in files:
            splitFilename = file.split("_")

            if "parameters" in splitFilename[2]:
                #print(splitFilename)

                csvReader = csv.reader(open(os.path.join(root, file)))

                #print(next(csvReader)) # print and skip headers

                for row in csvReader:
                    benchmarkClass: str = row[0]
                    benchmarkDesc: str = row[1]
                    benchmarkName: str = row[2]
                    datasetName: str = row[3]
                    datasetSize: int = row[4]
                    forks: int = row[5]
                    jitEnabled: bool = row[6]
                    subTimestamp: str = row[7]
                    jvmArgs: str = row[8]
                    # mean runtime needs to be calculated, not parsed.
                    iterations = row[10]
                    measurementTime = row[11]
                    mode = row[12]
                    operationsPerInvocation = row[13]
                    # overall runtime needs to be calculated, not parsed.
                    # score needs to be calculated, not parsed.
                    threads = row[16]
                    timeUnit = row[17]
                    timestamp = row[18]
                    warmupIterations = row[19]
                    warmupPerformed = row[20]
                    warmupTime = row[21]

                        # pass name and timestamp to BenchmarkInformation class
                    benchmarkInformation: BenchmarkInformation = BenchmarkInformation(root, splitFilename[1])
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

                    informationList.append(benchmarkInformation)
    return informationList