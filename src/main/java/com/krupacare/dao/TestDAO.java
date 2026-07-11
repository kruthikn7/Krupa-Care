package com.krupacare.dao;

import com.krupacare.model.TestType;
import java.util.List;

public interface TestDAO {
    int addTest(TestType test);
    List<TestType> getAllTests();
    TestType getTestById(int testId);
    List<String> getDistinctCategories();
    boolean updateTest(TestType test);
    boolean updatePrice(int testId, double price);
    boolean deleteTest(int testId);
}
