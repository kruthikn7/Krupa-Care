package com.krupacare.dao;

import com.krupacare.model.Bill;
import java.util.List;
import java.util.Map;

public interface BillDAO {
    int addBill(Bill bill);
    List<Bill> getBillsByDate(String date);          // day-wise  (yyyy-MM-dd)
    List<Bill> getBillsByMonth(int year, int month);  // month-wise
    List<Bill> getBillsByYear(int year);              // year-wise
    Map<String, Double> getCategoryWiseTotal(String fromDate, String toDate); // category-wise breakdown
    List<Bill> getBillsByPatient(int patientId);
    double getTotalRevenue(String fromDate, String toDate);
    List<Bill> getRecentBills(int limit);
    List<Bill> searchBills(String patientName, String patientNo, String billId, String labNo, String status);
    List<Bill> getDueBills();
    void markPrinted(int billId);
    List<Bill> getBillsByDateRange(String fromDate, String toDate); // arbitrary range, e.g. month-to-month
}
