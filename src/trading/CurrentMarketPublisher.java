package trading;


import java.util.ArrayList;
import java.util.HashMap;

public class CurrentMarketPublisher {
    private static volatile CurrentMarketPublisher instance;
    private final HashMap<String, ArrayList<CurrentMarketObserver>> filters;

    private CurrentMarketPublisher() {
        filters = new HashMap<>();
    }

    public static CurrentMarketPublisher getInstance() {
        if (instance == null) {
            synchronized(CurrentMarketPublisher.class) {
                if (instance == null) {
                    instance = new CurrentMarketPublisher();
                }
            }
        }
        return instance;
    }

    public synchronized void subscribeCurrentMarket(String symbol, CurrentMarketObserver cmo) {
        filters.computeIfAbsent(symbol, _ -> new ArrayList<>());
        if (!filters.get(symbol).contains(cmo)) {
            filters.get(symbol).add(cmo);
        }
    }

    public synchronized void unSubscribeCurrentMarket(String symbol, CurrentMarketObserver cmo) {
        if (filters.containsKey(symbol)) {
            filters.get(symbol).remove(cmo);
        }
    }

    public synchronized void acceptCurrentMarket(String symbol, CurrentMarketSide buySide, CurrentMarketSide sellSide) {
        if (!filters.containsKey(symbol)) return;
        for (CurrentMarketObserver observer : filters.get(symbol)) {
            observer.updateCurrentMarket(symbol, buySide, sellSide);
        }
    }
}
