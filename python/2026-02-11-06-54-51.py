# %%
from collections import defaultdict
from dataclasses import dataclass

import pandas as pd
import os
import csv
import statistics

from parser.parser import parseTimestamp
from models import models
import matplotlib.pyplot as plt
import numpy as np


datasetOne: list[models.FileDatapoint] = parseTimestamp("2026-02-11-06-54-51")

for (fileDatapoint) in datasetOne:

    if not fileDatapoint.filtered:
        continue

    if not fileDatapoint.isTotal:
        continue

    # print(fileDatapoint.benchmarkInformation.benchmarkName) results in 4 datapoints, which includes only relevant data from the totals.

    filteredDatapoints = fileDatapoint.excludeMethodsBy("java")
    apache = filteredDatapoints.excludeMethodsBy("S3112824")
    S3112824 = filteredDatapoints.excludeMethodsBy("org.apache")


    plt.hist(filteredDatapoints.powerValues(), bins=100)




