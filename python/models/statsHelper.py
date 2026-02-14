import pandas as pd
import numpy as np
import seaborn as sns
import matplotlib.pyplot as plt
from scipy import stats

def calc_central_tendency(data: dict[str, list[float]], column):
    values = data[column] # e.g. what method


    mean = float(np.mean(values))
    mode = float(stats.mode(values)[0])
    median = float(np.median(values))

    print(f"Statistics for {column}: ")
    print(f"Mean: {mean}, Median: {median}, Mode: {mode}")
    return mean, median, mode
