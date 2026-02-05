package com.greenko;

import com.greenko.analytics.OrderAnalytics;
import com.greenko.analytics.OrderAnalytics.AnalyticsSummary;
import com.greenko.model.Order;
import com.greenko.util.OrderLoader;

import java.util.List;
import java.util.Map;

public class OrderAnalyticsRunner {
    public static void main(String[] args) {
        String csvPath = args.length > 0 ? args[0] : "orders.csv";
        List<Order> orders = OrderLoader.loadOrders(csvPath);

        OrderAnalytics analytics = new OrderAnalytics();
        AnalyticsSummary summary = analytics.computeAllInParallel(orders);

        System.out.println("Total revenue (DELIVERED): " + summary.getTotalRevenueDelivered());
        System.out.println("Revenue per city:");
        printMap(summary.getRevenuePerCity());
        System.out.println("Top 3 categories by revenue:");
        printMap(summary.getTop3CategoriesByRevenue());
    }

    private static void printMap(Map<String, Double> map) {
        map.forEach((key, value) -> System.out.println("  " + key + " -> " + value));
    }
}
