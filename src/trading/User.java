package trading;

import java.util.HashMap;
import java.util.Map;

public class User implements CurrentMarketObserver {
    private final String userId;
    private final Map<String, TradableDTO> tradables;
    private final Map<String, CurrentMarketSide[]> currentMarkets;  // New field

    public User(String userId) throws DataValidationException {
        if (userId == null || !userId.matches("[A-Z]{3}")) {
            throw new DataValidationException("Invalid user id: " + userId);
        }
        this.userId = userId;
        this.tradables = new HashMap<>();
        this.currentMarkets = new HashMap<>();
    }

    public String getUserId() {
        return userId;
    }

    public void updateTradable(TradableDTO dto) {
        if (dto == null) return;
        tradables.put(dto.tradableId(), dto);
    }


    @Override
    public void updateCurrentMarket(String symbol, CurrentMarketSide buySide, CurrentMarketSide sellSide) {
        CurrentMarketSide[] sides = new CurrentMarketSide[2];
        sides[0] = buySide;
        sides[1] = sellSide;
        currentMarkets.put(symbol, sides);
    }


    public String getCurrentMarkets() {
        StringBuilder sb = new StringBuilder();
        for (String symbol : currentMarkets.keySet()) {
            CurrentMarketSide[] sides = currentMarkets.get(symbol);
            sb.append(symbol).append("   ")
                    .append(sides[0].toString())
                    .append(" - ")
                    .append(sides[1].toString())
                    .append("\n");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("  User Id: " + userId + "\n");
        for (TradableDTO dto : tradables.values()) {
            sb.append("\t").append(dto).append("\n");
        }
        return sb.toString();
    }
}










//package trading;
//
//import java.util.HashMap;
//import java.util.Map;
//
//public class User {
//    private final String userId;
//    private final Map<String, TradableDTO> tradables;
//
//    public User(String userId) throws DataValidationException {
//        if (userId == null || !userId.matches("[A-Z]{3}")) {
//            throw new DataValidationException("Invalid user id: " + userId);
//        }
//        this.userId = userId;
//        this.tradables = new HashMap<>();
//    }
//
//
//
//    public void updateTradable(TradableDTO dto) {
//        if (dto == null) return;
//        tradables.put(dto.tradableId(), dto);
//    }
//
//    @Override
//    public String toString() {
//        StringBuilder sb = new StringBuilder("  User Id: " + userId + "\n");
//        for (TradableDTO dto : tradables.values()) {
//            sb.append("\t").append(dto).append("\n");
//        }
//        return sb.toString();
//    }
//}

