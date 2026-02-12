# %%
import csv
import os
import numpy as np
import pandas as pd
import seaborn as seaborn


from dataclasses import dataclass


@dataclass
class Result:
    processId: str
    timestamp: str
    data: list

#<processID>-<timestamp>/<all OR app>/<evolution OR runtime OR total>/
#for evolution, files are all named:
# joularJX-<processID>-<method>-evolution.csv
#for runtime, there are two sub-directories: calltress, methods
# for methods, files are all named:
# joularJX-<processID>-<timestampMillis>-"all-methods-power".csv
# for calltrees, files are all named:
# joularJX-<processID>-"all-call-trees-power".csv
#for total, there are two sub-directories: calltress, methods
# for methods, files are all named:
# joularJX-<processID>-"all-methods-energy".csv
# for calltrees, files are all named:
# joularJX-<processID>-"all-call-trees-energy".csv

# between all, which is listed above, and app, there is no difference except there being
# the word "filtered" instead of "all" in the file name.

@dataclass
class AllMethodsPowerDatapoint:
    methodName: str
    value: float
    processId: int
    timestampMillis: int

@dataclass
class AllMethodsEnergyDatapoint:
    methodName: str
    value: float
    processId: int

@dataclass
class CallTreeDatapoint:
    callTree: str
    value: float
    processId: int

@dataclass
class EvolutionDatapoint:
    timestampMillis: int
    value: float
    methodName: str
    processId: int


baseDirectory = "../results"
joularJXDirectory = os.path.join(baseDirectory, "joularJX")
timestamp = "2026-01-29-17-50-31" # 2026-01-29-17-50-31 is the most recent timestamp with a valid result.
AggregatorsDirectory = os.path.join(baseDirectory, "aggregator") # .."results/aggregator"
timestampedAggregatorDirectory = os.path.join(AggregatorsDirectory, timestamp) # .. "results/aggregator/2026-01-27-12-53-06"

testingDirectory = os.path.join(joularJXDirectory, timestamp)
collectionTypeDirectory = os.path.join(testingDirectory, "MAPS")
collectionSubTypeDirectory = os.path.join(collectionTypeDirectory, "subtype")

subtypes = os.listdir(collectionSubTypeDirectory)

for file in subtypes:
    subtypeDirectory = os.path.join(collectionSubTypeDirectory, file)
    filesWithinSubtype = os.listdir()
    #print(filesWithinSubtype) 'commons' folder
    runDirectories = os.listdir(os.path.join(subtypeDirectory, "COMMONS"))
    #print(runDirectories) ['run-0']

    for runDirectory in runDirectories:
        runDirectory = os.path.join(subtypeDirectory, "COMMONS", runDirectory)
        print(runDirectory)
        for (dirpath, dirnames, filenames) in os.walk(runDirectory): # make note of the dirpath, dirnames, filenames
            for file in filenames:
                #print(os.path.join(dirpath, file))
                #df = pd.read_csv(os.path.join(dirpath, file), sep=";", header=None)
                #print(df)

                dirName = dirpath.split(timestamp + "/")[1]
                print(dirName)


                datapointsFromFile = []
                with open(os.path.join(dirpath, file), 'r') as csvfile:
                    reader = csv.reader(csvfile)

                    # if the current files name contains "all-methods-power", make a allMethodsDatapoint
                    for row in reader:
                        dirNameSplit = file.split("-")

                        #print(dirNameSplit)


                        lowerFile = file.lower()

                        # could logic this out to run add-all from file, based on columns, e.g. using a dictionary / map
                        if "all-methods-power" in lowerFile:
                            processId = dirNameSplit[1]
                            timestampMillis = dirNameSplit[2]

                            datapointsFromFile.append(AllMethodsPowerDatapoint(methodName=row[0], value=float(row[1]), processId=int(processId), timestampMillis=int(timestampMillis)))
                            print(datapointsFromFile[-1].__dict__)

                        elif "all-methods-energy" in lowerFile:
                            processId = dirNameSplit[1]

                            datapointsFromFile.append(AllMethodsEnergyDatapoint(methodName=row[0], value=float(row[1]), processId=int(processId)))

                        elif "all-call-trees-power" in lowerFile:
                            processId = dirNameSplit[1]

                            datapointsFromFile.append(CallTreeDatapoint(callTree=row[0], value=float(row[1]), processId=int(processId)))

                        elif "filtered-call-trees-power" in lowerFile:
                            processId = dirNameSplit[1]

                            datapointsFromFile.append(CallTreeDatapoint(callTree=row[0], value=float(row[1]), processId=int(processId)))

                        elif "filtered-methods-energy" in lowerFile:
                            processId = dirNameSplit[1]

                            datapointsFromFile.append(AllMethodsEnergyDatapoint(methodName=row[0], value=float(row[1]), processId=int(processId)))
                        elif "filtered-methods-power" in lowerFile:
                            processId = dirNameSplit[1]
                            timestampMillis = dirNameSplit[2]

                            datapointsFromFile.append(AllMethodsPowerDatapoint(methodName=row[0], value=float(row[1]), processId=int(processId), timestampMillis=int(timestampMillis)))
                        elif "evolution" in lowerFile:
                            processId = dirNameSplit[1]
                            methodName = dirNameSplit[2]

                            datapointsFromFile.append(EvolutionDatapoint(timestampMillis=int(row[0]), value=float(row[1]), methodName=methodName, processId=int(processId)))
                        else:
                            print(f"Undefined file type: {file}, fix me in the parser!")
                    # datapoints from file are now stored in datapointsFromFile
                    # write datapoints to new csv file



                    #print(f"Jupyter notebook location: {os.getcwd()}")
                    # make the directories if they dont already exist.
                    os.makedirs(AggregatorsDirectory, exist_ok=True)
                    os.makedirs(timestampedAggregatorDirectory, exist_ok=True) # "../results/aggregator/<timestamp>"
                    os.makedirs(os.path.join(timestampedAggregatorDirectory, "joularJX"), exist_ok=True) # "../results/aggregator/<timestamp>/joularJX"




                    fileName = dirName.split(processId + "-")[1]
                    prefixDirectory = dirName.partition("/" + processId)[0] # the type of benchmark that was run, and its run iteration.

                    for x in fileName:
                        fileName = fileName.replace("/", "-")

                    #print(fileName)

                    filePath = os.path.join(timestampedAggregatorDirectory, "joularJX", prefixDirectory, processId, fileName + ".csv")
                    os.makedirs(os.path.dirname(filePath), exist_ok=True)


                    # open with append mode, write the line for headers, and at every iteration before
                    # if csv has content already, don't bother writing headers, just append data only
                    fileExists = os.path.isfile(filePath)

                    if not fileExists or os.path.getsize(filePath) == 0:
                        print("File does not exist or is empty, writing headers")
                        with open(filePath, "w", newline="") as aggregatedFile:
                            writer = csv.writer(aggregatedFile)
                            writer.writerow(datapointsFromFile[0].__dict__.keys())

                    with open(filePath, "a", newline="") as aggregatedFile:
                        writer = csv.writer(aggregatedFile)

                        for datapoint in datapointsFromFile:
                            writer.writerow(datapoint.__dict__.values())


            # do grouping logic



        csvfile.close()
# # %%
# # results aggregator logic here
#
# resultsDirectory = os.path.join(AggregatorsDirectory, timestamp, "joularJX")
#
# # going deeper at each level, using this instead of os.walk because I'm unfamiliar, will refactor once its just "working" most likely.
# # for every csv file within any sub-directory, grab the results
# for file in os.listdir(resultsDirectory):
#     for subdir in os.listdir(os.path.join(resultsDirectory, file)):
#         for collectionSubTypeDirectory in os.listdir(os.path.join(resultsDirectory, file, subdir)):
#             for softwareDir in os.listdir(os.path.join(resultsDirectory, file, subdir, collectionSubTypeDirectory)):
#                 for run in os.listdir(os.path.join(resultsDirectory, file, subdir, collectionSubTypeDirectory, softwareDir)):
#                     for resultsFromProcess in os.listdir(os.path.join(resultsDirectory, file, subdir, collectionSubTypeDirectory, softwareDir, run)):
#                         for resultFile in os.listdir(os.path.join(resultsDirectory, file, subdir, collectionSubTypeDirectory, softwareDir, run, resultsFromProcess)):
#                             print(resultFile)
#
#                             # nested loops stocks >>>>
#
#
#
#
#
#
# # %%
