import csv
import os
from collections import defaultdict

from models import models
from models.models import JoularJXResult, FileDatapoint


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

    for (root, dirs, files) in os.walk("../results/aggregator/" + timestamp):
        if not (root == "../results/aggregator/" + timestamp):
            continue  # dont care about any files outside the root directory for now.

        for (file) in files:
            splitFilename = file.split(
                "_")  # contains 3 parts, the timestamp, name of the benchmark conducted, and the type of data within the CSV.
            fileName = splitFilename[1]



            FileDatapoint = models.FileDatapoint(parseJoularJXCSV(root, file), timestamp, fileName, splitFilename[2])

    return datapoints


def parseJMHParameters(root: str) -> list[models.BenchmarkInformation]:
    benchmarkInformation: list[models.BenchmarkInformation] = []