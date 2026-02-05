package com.greenko.analytics;

import com.greenko.model.Order;
import com.greenko.model.OrderStatus;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class OrderAnalytics {

    public double totalRevenueDelivered(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(Order::getAmount)
                .sum();
    }

    public Map<String, Double> revenuePerCity(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .collect(Collectors.groupingBy(
                        Order::getCity,
                        Collectors.summingDouble(Order::getAmount)
                ));
    }

    public Map<String, Double> top3CategoriesByRevenue(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .collect(Collectors.groupingBy(
                        Order::getCategory,
                        Collectors.summingDouble(Order::getAmount)
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new
                ));
    }

    public AnalyticsSummary computeAllInParallel(List<Order> orders) {
        ExecutorService executor = Executors.newFixedThreadPool(3);
        try {
            Callable<Double> totalRevenueTask = () -> totalRevenueDelivered(orders);
            Callable<Map<String, Double>> revenuePerCityTask = () -> revenuePerCity(orders);
            Callable<Map<String, Double>> topCategoriesTask = () -> top3CategoriesByRevenue(orders);

            Future<Double> totalRevenueFuture = executor.submit(totalRevenueTask);
            Future<Map<String, Double>> revenuePerCityFuture = executor.submit(revenuePerCityTask);
            Future<Map<String, Double>> topCategoriesFuture = executor.submit(topCategoriesTask);

            return new AnalyticsSummary(
                    totalRevenueFuture.get(),
                    revenuePerCityFuture.get(),
                    topCategoriesFuture.get()
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Parallel analytics interrupted", e);
        } catch (ExecutionException e) {
            throw new RuntimeException("Parallel analytics failed", e);
        } finally {
            executor.shutdown();
        }
    }

    public static class AnalyticsSummary {
        private final double totalRevenueDelivered;
        private final Map<String, Double> revenuePerCity;
        private final Map<String, Double> top3CategoriesByRevenue;

        public AnalyticsSummary(double totalRevenueDelivered,
                                Map<String, Double> revenuePerCity,
                                Map<String, Double> top3CategoriesByRevenue) {
            this.totalRevenueDelivered = totalRevenueDelivered;
            this.revenuePerCity = revenuePerCity;
            this.top3CategoriesByRevenue = top3CategoriesByRevenue;
        }

        public double getTotalRevenueDelivered() {
            return totalRevenueDelivered;
        }

        public Map<String, Double> getRevenuePerCity() {
            return revenuePerCity;
        }

        public Map<String, Double> getTop3CategoriesByRevenue() {
            return top3CategoriesByRevenue;
        }
    }
}

