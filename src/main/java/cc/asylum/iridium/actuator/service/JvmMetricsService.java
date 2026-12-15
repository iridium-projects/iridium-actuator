package cc.asylum.iridium.actuator.service;

import cc.asylum.iridium.core.component.Component;

import java.lang.management.ClassLoadingMXBean;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Collects JVM runtime metrics for the actuator metrics endpoint.
 */
@Component
public final class JvmMetricsService {

    /**
     * Returns the current JVM metrics.
     *
     * @return the metrics mapped by section
     */
    public Map<String, Object> metrics() {
        final RuntimeMXBean runtime = ManagementFactory.getRuntimeMXBean();
        final MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        final MemoryUsage nonHeap = ManagementFactory.getMemoryMXBean().getNonHeapMemoryUsage();
        final ThreadMXBean threads = ManagementFactory.getThreadMXBean();
        final ClassLoadingMXBean classes = ManagementFactory.getClassLoadingMXBean();
        final OperatingSystemMXBean os = ManagementFactory.getOperatingSystemMXBean();

        final Map<String, Object> metrics = new LinkedHashMap<>();

        metrics.put("uptime", runtime.getUptime());
        metrics.put("startTime", runtime.getStartTime());
        metrics.put("processors", Runtime.getRuntime().availableProcessors());

        metrics.put("memory", Map.of(
                "heap", memory(heap),
                "nonHeap", memory(nonHeap)));

        metrics.put("threads", Map.of(
                "count", threads.getThreadCount(),
                "peak", threads.getPeakThreadCount(),
                "daemon", threads.getDaemonThreadCount()));

        metrics.put("classes", Map.of(
                "loaded", classes.getLoadedClassCount(),
                "total", classes.getTotalLoadedClassCount(),
                "unloaded", classes.getUnloadedClassCount()));

        metrics.put("gc", garbageCollectors());

        metrics.put("system", Map.of(
                "name", property("os.name"),
                "version", property("os.version"),
                "arch", os.getArch(),
                "loadAverage", os.getSystemLoadAverage()));

        metrics.put("runtime", Map.of(
                "java", property("java.version"),
                "vendor", property("java.vendor"),
                "vm", property("java.vm.name"),
                "vmVersion", property("java.vm.version")));

        return metrics;
    }

    private static Map<String, Object> memory(final MemoryUsage usage) {
        return Map.of(
                "used", usage.getUsed(),
                "committed", usage.getCommitted(),
                "max", usage.getMax());
    }

    private static Map<String, Object> garbageCollectors() {
        long count = 0;
        long time = 0;
        final List<Map<String, Object>> collectors = new ArrayList<>();

        for (final GarbageCollectorMXBean collector : ManagementFactory.getGarbageCollectorMXBeans()) {
            final long collectorCount = Math.max(collector.getCollectionCount(), 0);
            final long collectorTime = Math.max(collector.getCollectionTime(), 0);

            count += collectorCount;
            time += collectorTime;
            collectors.add(Map.of(
                    "name", collector.getName(),
                    "count", collectorCount,
                    "time", collectorTime));
        }

        return Map.of(
                "count", count,
                "time", time,
                "collectors", collectors);
    }

    private static String property(final String name) {
        final String value = System.getProperty(name);
        return value == null ? "unknown" : value;
    }
}
