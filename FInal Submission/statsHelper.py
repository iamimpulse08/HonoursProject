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


def calc_variance(data: dict[str, list[float]], column):
    variance = float(np.var(data[column]))

    print(f"Variance for {column}: {variance}")
    return variance

def calc_standard_deviation(data: dict[str, list[float]], column):
    std_deviation = float(np.std(data[column]))
    print(f"Standard Deviation for {column}: {std_deviation}")
    return std_deviation

def calc_quartiles(data: dict[str, list[float]], column):
    q1 = float(np.percentile(data[column], 25))
    q3 = float(np.percentile(data[column], 75))
    iqr = q3 - q1
    print(f"Interquartile Range for {column}: {iqr}, Q1: {q1}, Q3: {q3}")
    return iqr, q1, q3