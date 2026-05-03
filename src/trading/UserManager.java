package trading;

import java.util.TreeMap;

public class UserManager {
    private static UserManager instance;
    private final TreeMap<String, User> users;

    private UserManager() {
        users = new TreeMap<>();
    }

    public static UserManager getInstance() {
        if (instance == null) {
            instance = new UserManager();
        }
        return instance;
    }

    public void init(String[] usersIn) throws DataValidationException {
        if (usersIn == null) {
            throw new DataValidationException("User array is null.");
        }
        for (String userId : usersIn) {
            User user = new User(userId);
            users.put(userId, user);
        }
    }

    public void updateTradable(String userId, TradableDTO dto) throws DataValidationException {
        if (userId == null) {
            throw new DataValidationException("User id is null.");
        }
        if (dto == null) {
            throw new DataValidationException("TradableDTO is null.");
        }
        User user = users.get(userId);
        if (user == null) {
            throw new DataValidationException("User does not exist: " + userId);
        }
        user.updateTradable(dto);
    }


    public User getUser(String userId) throws DataValidationException {
        if (userId == null) {
            throw new DataValidationException("User id is null.");
        }
        User user = users.get(userId);
        if (user == null) {
            throw new DataValidationException("User does not exist: " + userId);
        }
        return user;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (User user : users.values()) {
            sb.append(user.toString()).append("\n");
        }
        return sb.toString();
    }
}








