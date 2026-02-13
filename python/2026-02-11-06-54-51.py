# %%
from collections import defaultdict
from dataclasses import dataclass

import pandas as pd
import os
import csv
import statistics

from parser.parser import parseTimestamp
from models import models


datasetOne: list[models.FileDatapoint] = parseTimestamp("2026-02-11-06-54-51")





