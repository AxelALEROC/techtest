package com.chakray.techtest.application.query;

import com.chakray.techtest.domain.model.User;
import java.util.List;

public interface UserSortProcessor {

    List<User> apply(List<User> users, String sortedBy);
}
