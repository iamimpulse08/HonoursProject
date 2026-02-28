import os
import textwrap

import pandas as pd

from statistical_analysis import shorten_and_fix_class_name, shorten_class_name
import seaborn as sns
import matplotlib.pyplot as plt

larger_font = 22
smaller_font = 16
tiny_font = 12

plt.rc("axes", labelsize=larger_font)
plt.rc("xtick", labelsize=larger_font)
plt.rc("ytick", labelsize=larger_font)
plt.rc("legend", fontsize=smaller_font)
plt.rc("figure", titlesize=larger_font)
plt.style.use("seaborn-v0_8-whitegrid")

def get_violin_styling(classes):
    palette = sns.color_palette("colorblind", n_colors=len(classes))
    violin_styling = dict(inner="quartile", log_scale=True, edgecolor="black", palette=palette)
    return violin_styling

def violin_swarm_plot_per_method(dataset: pd.DataFrame, path, legend: bool):
    classes = dataset["class"].unique()
    method_names = dataset["method"].unique()
    violin_styling = get_violin_styling(classes)

    for method in method_names:
        fig, ax = plt.subplots(figsize=(24, 12))

        subset = dataset[dataset["method"] == method]

        sns.violinplot(x="class", y="value", data=subset, hue="class", legend=legend, **violin_styling)
        sns.stripplot(x="class", y="value", data=subset, color="black", log_scale=True)

        ax.set_title(f"{method} across {len(subset.groupby('class'))} classes")
        ax.set_ylabel("Energy (Joules)")

        tickLabels = []
        for tick in ax.get_xticklabels():
            class_name = tick.get_text()
            count = len(subset[subset["class"] == class_name])

            tickLabels.append(f"{shorten_and_fix_class_name(class_name)}: n=({count})")

        ax.set_xticks(range(len(tickLabels)))
        ax.set_xticklabels(tickLabels, rotation=45, fontsize=tiny_font)
        #ax.set_xlabel("class (n = energy samples)", labelpad=20)
        ax.set_xlabel("")

        ax.yaxis.grid(True, linestyle="--", which="both", color="gray", alpha=0.3)

        if legend:
            handles, labels = ax.get_legend_handles_labels()
            ax.legend(handles,
                      [shorten_and_fix_class_name(label) for label in labels],
                      loc="upper center", bbox_to_anchor=(0.5, -0.15), labelspacing=0.7, ncol=5)
            plt.subplots_adjust(bottom=0.1)

        fig.suptitle(
            f"Apache Commons Collections 4 - Distribution of '{method}' with {len(subset)} total energy measurements",
            fontweight="bold")
        plt.tight_layout()

        filename = f"{method}.png"
        filename_path = os.path.join(path, filename)

        plt.savefig(filename_path)
        plt.close(fig)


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