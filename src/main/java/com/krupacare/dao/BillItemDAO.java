package com.krupacare.dao;

import com.krupacare.model.BillItem;
import java.util.List;

public interface BillItemDAO {
    int addBillItem(BillItem item);
    List<BillItem> getItemsByBill(int billId);
}
