package com.krupacare.dao;

import com.krupacare.model.RefCenter;
import java.util.List;

public interface RefCenterDAO {
    int addRefCenter(RefCenter refCenter);
    List<RefCenter> getAllRefCenters();
}
