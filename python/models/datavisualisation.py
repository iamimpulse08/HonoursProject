import os
import textwrap

import pandas as pd

from statistical_analysis import shorten_and_fix_class_name, shorten_class_name
import seaborn as sns
import matplotlib.pyplot as plt




# def violin_swarm_plot_per_method_per_class(dataset: pd.DataFrame, path, legend: bool = True):
#     classes = dataset["class"].unique()
#     method_names = dataset["method"].unique()
#     violin_styling = get_violin_styling(classes)
#
#     method_bounds = {}
#     filtered_subset = dataset[["method", "class", "value"]].query("@lower <= value <= @upper")
#
#     # this could probably do with being a function in statsHelper.
#     for method in method_names:
#         method_data = filtered_subset[filtered_subset["method"] == method]["value"]
#         if len(method_data) == 0:
#             continue
#             # record the min and max in a dict for the specific method name.
#         method_bounds[method] = (min(method_data), max(method_data))
#
#     for cls in classes:
#         for method in method_names:
#             subset = filtered_subset[((filtered_subset["method"] == method) & (filtered_subset["class"] == cls))]
#             if len(subset) == 0:
#                 continue
#
#             fig, ax = plt.subplots(figsize=(12, 12))
#             sns.violinplot(x="class", y="value", data=subset, ax=ax, legend=legend, **violin_styling)
#             sns.stripplot(x="class", y="value", data=subset, color="black" ,ax=ax, log_scale=True)
#             #sns.boxplot(x="class", y="value", data=subset, ax=ax)
#
#
#
#
#             split_class_name = shorten_class_name(cls)
#
#             title = f"{split_class_name} - {method} distribution for {len(subset)} power readings"
#             wrapped_title = textwrap.fill(title, width=50)
#             ax.set_title(wrapped_title, fontsize=12, pad=10)
#
#             ax.set_ylabel("Energy (Joules)")
#             ax.set_xlabel("Count")
#             #ax.set_xticklabels(ax.get_xticklabels())
#             fig.suptitle("Power readings across classes")
#
#             plt.tight_layout()
#             ax.set_yscale("log")
#
#
#             filename = os.path.join(path, f"{split_class_name}-{method}.png")
#             plt.savefig(filename)
#             plt.close(fig)