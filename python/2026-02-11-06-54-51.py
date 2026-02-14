# %%
from collections import defaultdict

import matplotlib.pyplot as plt
import seaborn as sns
import numpy as np
import pandas as pd

from scipy import stats
from models.parser import parseTimestamp
from models import models
from models.statsHelper import calc_central_tendency

datasetOne: list[models.FileDatapoint] = parseTimestamp("2026-02-11-06-54-51")

# group up the datapoints by benchmark class
groupedDatasetOne: dict[str, list[models.FileDatapoint]] = defaultdict(list)
for (fileDatapoint) in datasetOne:
    groupedDatasetOne[fileDatapoint.benchmarkInformation.benchmarkClass].append(fileDatapoint)




for (className, datapoints) in groupedDatasetOne.items():
    print(f"{className}, : {len(datapoints)}") # 4 datapoints for each class that was benchmarked.

    for (fileDatapoint) in datapoints:

        if not fileDatapoint.filtered:
            continue

        if not fileDatapoint.isTotal:
            continue

        # print(fileDatapoint.benchmarkInformation.benchmarkName) results in 4 datapoints, which includes only relevant data from the totals.

        filteredDatapoints = fileDatapoint.excludeMethodsBy("java")

        # due to JIT optimisations, some methods end up with VASTLY different power values,
        # this is because the methods are IN-LINED by JIT,
        # resulting in most of the work being performed in another method.


        apache = filteredDatapoints.excludeMethodsBy("S3112824")
        S3112824 = filteredDatapoints.excludeMethodsBy("org.apache")

        S3112824_methodValuesMap: dict[str, list[float]] = S3112824.mapOfMethodToPowerValues()
        apache_methodValuesMap: dict[str, list[float]] = apache.mapOfMethodToPowerValues()

        for (method, values) in S3112824_methodValuesMap.items():
            mean, median, mode = calc_central_tendency(S3112824_methodValuesMap, method)

            sns.histplot(values, kde=True)
            plt.axvline(mean, color='r', linestyle='dashed', linewidth=1, label='Mean: {:.2f}'.format(mean))
            plt.axvline(median, color='g', linestyle='dashed', linewidth=1, label='Median: {:.2f}'.format(median))
            plt.axvline(mode, color='b', linestyle='dashed', linewidth=1, label='Mode: {:.2f}'.format(mode))
            plt.title(f"{method} Distribution")
            plt.legend()
            plt.show()






