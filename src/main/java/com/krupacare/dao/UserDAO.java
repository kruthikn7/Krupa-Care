package com.krupacare.dao;

import com.krupacare.model.User;

public interface UserDAO {
    int addUser(User user);
    User getUserByUsername(String username);
}
