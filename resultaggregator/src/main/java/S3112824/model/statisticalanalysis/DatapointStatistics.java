package S3112824.model.statisticalanalysis;

import com.s3112824.aggregator.model.AggregatedDatapoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DatapointStatistics {

    private final Map<Long, AggregatedDatapoint> datapointsMap;
    private final List<AggregatedDatapoint> aggregatedDatapoints;

    private Statistic energyStatistic;
    private Statistic cpuStatistic;
    private Statistic memoryStatistic;

    private enum StatisticType {
        ENERGY, CPU, MEMORY
    }

    public DatapointStatistics(Map<Long, AggregatedDatapoint> datapointsMap) {
        this.datapointsMap = datapointsMap;
        this.aggregatedDatapoints = new ArrayList<>(datapointsMap.values());
    }

    private Statistic calculateStatistics(StatisticType statisticType) {
        Statistic statisticalData = new Statistic();
        switch (statisticType) {
            case CPU -> {

            }
            case MEMORY -> {

            }
            case ENERGY -> {

            }
        }
        return null;
    }

    public void calculateAllStatistics() {
        energyStatistic = calculateStatistics(StatisticType.ENERGY);
        cpuStatistic = calculateStatistics(StatisticType.CPU);
        memoryStatistic = calculateStatistics(StatisticType.MEMORY);
    }

    private Statistic getStatistics(StatisticType statisticType) {
        return switch (statisticType) {
            case ENERGY -> energyStatistic;
            case CPU -> cpuStatistic;
            case MEMORY -> memoryStatistic;
        };
    }

    public List<AggregatedDatapoint> getAggregatedDatapoints() {
        return aggregatedDatapoints;
    }

    public Map<Long, AggregatedDatapoint> getDatapointsMap() {
        return datapointsMap;
    }

    public Statistic getEnergyStatistics() {
        return energyStatistic;
    }

    public Statistic getCpuStatistics() {
        return cpuStatistic;
    }

    public Statistic getMemoryStatistics() {
        return memoryStatistic;
    }


}
