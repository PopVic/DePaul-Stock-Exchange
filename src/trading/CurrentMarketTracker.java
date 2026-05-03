package trading;


import prices.Price;
import prices.InvalidPriceException;
import prices.PriceFactory;

public class CurrentMarketTracker {
    private static volatile CurrentMarketTracker instance;

    private CurrentMarketTracker() { }

    public static CurrentMarketTracker getInstance() {
        if (instance == null) {
            synchronized(CurrentMarketTracker.class) {
                if (instance == null) {
                    instance = new CurrentMarketTracker();
                }
            }
        }
        return instance;
    }

    public void updateMarket(String symbol, Price buyPrice, int buyVolume,
                             Price sellPrice, int sellVolume) {

        boolean noBuy = (buyPrice == null || buyVolume == 0);
        boolean noSell = (sellPrice == null || sellVolume == 0);

        if (noBuy) buyPrice = PriceFactory.makePrice(0);
        if (noSell) sellPrice = PriceFactory.makePrice(0);

        Price width;
        try {
            if (noBuy || noSell) {
                width = PriceFactory.makePrice(0);
            } else {
                width = sellPrice.subtract(buyPrice);
            }
        } catch (InvalidPriceException e) {
            width = PriceFactory.makePrice(0);
        }

        CurrentMarketSide buySide = new CurrentMarketSide(buyPrice, buyVolume);
        CurrentMarketSide sellSide = new CurrentMarketSide(sellPrice, sellVolume);


        System.out.println("*********** Current Market ***********");
        System.out.printf("* %-4s  %s - %s [%s]%n", symbol, buySide, sellSide, width.toString());
        System.out.println("**************************************");

        CurrentMarketPublisher.getInstance().acceptCurrentMarket(symbol, buySide, sellSide);
    }






}
