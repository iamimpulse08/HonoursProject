import csv
import os

from models.models import JoularJXResult, FileDatapoint, BenchmarkInformation, JmhResult


def parseJoularJXCSV(root: str, file: str) -> list[JoularJXResult]:
    with open(os.path.join(root, file), 'r', newline='') as csvfile:
        reader = csv.reader(csvfile)
        next(reader) # skip headers

        rows = []

        for row in reader:
            result = JoularJXResult(row[0], int(row[1]), int(row[2]), float(row[3]), int(row[4]), int(row[5]))
            rows.append(result)
        # data, timestamp, benchmarkName, typeOfData
    return rows

def parseTimestamp(timestamp: str) -> list[FileDatapoint]:

    allDatapoints: list[FileDatapoint] = []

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
            associatedBenchmarkResultFile: str = find_associated_benchmark_result_csv(root, className)

            benchmarkInformation: BenchmarkInformation = parse_benchmark_csv(associatedParametersFile, className)

            JMHResults: list[JmhResult] = parse_jmh_csv(associatedBenchmarkResultFile)
            JoularJXResults: list[JoularJXResult] = parseJoularJXCSV(root, file) # all results from the file.
            # check what type of data is being parsed.
            typeOfData: str = splitFilename[2]

            isTotal: bool = False
            isFiltered: bool = False
            if "total" in typeOfData:
                isTotal = True

            if "filtered" in typeOfData:
                isFiltered = True


            fileDatapoint: FileDatapoint = FileDatapoint(JoularJXResults, timestamp, benchmarkInformation, JMHResults)
            fileDatapoint.setTotal(isTotal)
            fileDatapoint.setFiltered(isFiltered)

            allDatapoints.append(fileDatapoint)

    print("Gathered all datapoints for timestamp: " + timestamp + ". Found " + str(len(allDatapoints)) + " datapoints.")
    return allDatapoints

def find_associated_benchmark_result_csv(root: str, className: str) -> str:
    root = os.path.join(root, "JMH-Results")
    for (dirpath, dirnames, filenames) in os.walk(root):
        for file in filenames:

            splitFilename = file.split("_")

            if className in splitFilename[1]:
                if "benchmark-results" in splitFilename[2]:
                    return os.path.join(dirpath, file)
    raise Exception("No benchmark-results file found for benchmark class: " + className + " in " + root)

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

def parse_jmh_csv(file: str) -> list[JmhResult]:
    csvReader = csv.reader(open(file))
    csvReader.__next__() # skip headers

    jmh_results: list[JmhResult] = []

    for row in csvReader:
        class_name: str = row[0]
        measurementUnit: str = row[6]

        duration: int = int(row[7])
        endTime: int = int(row[8])
        methodName: str = row[9]
        startTime: int = int(row[10])
        operationScore = float(row[12])

        jmh_result = JmhResult(class_name, startTime, endTime, methodName, operationScore, duration, measurementUnit)
        jmh_results.append(jmh_result)

    return jmh_results
