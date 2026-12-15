package com.restaurant.service;

import com.restaurant.model.enums.OrderStatus;
import com.restaurant.model.order.Order;
import com.restaurant.model.order.OrderItem;
import com.restaurant.repository.Repository;

import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

/** Daily figures for the manager: revenue and what sold. Only paid orders count. */
public class ReportService {
    private final Repository<Order> orderRepo;

    public ReportService(Repository<Order> orderRepo) {
        this.orderRepo = orderRepo;
    }

    /** Sum of the bill totals paid on that day. */
    public double revenueOn(LocalDate day) {
        double revenue = 0;
        for (Order order : orderRepo.findAll()) {
            if (isPaidOn(order, day)) {
                revenue += order.getBill().getTotal();
            }
        }
        return Math.round(revenue * 100) / 100.0;
    }

    /** Item name -> how many were sold that day, sorted by name. */
    public Map<String, Integer> itemCountsOn(LocalDate day) {
        Map<String, Integer> counts = new TreeMap<>();
        for(Order order : orderRepo.findAll()) {
            if(isPaidOn(order,day)) {
                for(OrderItem orderItem : order.getItems()) {
                    if(!counts.containsKey(orderItem.getName())) {
                        counts.put(orderItem.getName(), orderItem.getQuantity());
                    }
                    else {
                        counts.put(orderItem.getName(), orderItem.getQuantity() + counts.get(orderItem.getName()));
                    }
                }
            }
        }

        return counts;
    }

    private boolean isPaidOn(Order order, LocalDate day) {
        return order.getStatus() == OrderStatus.PAID && order.getBill() != null
                && order.getBill().getPaidAt().toLocalDate().equals(day);
    }
}
