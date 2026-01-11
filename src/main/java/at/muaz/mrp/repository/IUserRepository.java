package at.muaz.mrp.repository;

import at.muaz.mrp.domain.User;

public interface IUserRepository {
    boolean create(User u);
    boolean verify(String username, String password);
    User profile(String username);
    boolean update(String username, User updatedUser);
}