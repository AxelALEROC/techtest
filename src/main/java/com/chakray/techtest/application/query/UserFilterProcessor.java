package com.chakray.techtest.application.query;

import com.chakray.techtest.domain.model.User;
import java.util.List;

public interface UserFilterProcessor {

    List<User> apply(List<User> users, String filter);
}
