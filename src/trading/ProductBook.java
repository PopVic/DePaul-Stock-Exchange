package trading;

import prices.InvalidPriceException;
import prices.Price;
import prices.PriceFactory;

public class ProductBook {
    private final String product;
    private final ProductBookSide buySide;
    private final ProductBookSide sellSide;

    public ProductBook(String product) {
        if (product == null || !product.matches("[A-Z0-9.]{1,5}")) {
            throw new IllegalArgumentException("Invalid product symbol: " + product);
        }
        this.product = product;
        this.buySide = new ProductBookSide(BookSide.BUY);
        this.sellSide = new ProductBookSide(BookSide.SELL);
    }

    public TradableDTO add(Tradable t) throws DataValidationException {
        if (t == null) {
            throw new IllegalArgumentException("Cannot add a null Tradable");
        }
        TradableDTO dto;
        if (t.getSide() == BookSide.BUY) {
            dto = buySide.add(t);
        } else {
            dto = sellSide.add(t);
        }
        tryTrade();
        updateMarket();
        return dto;
    }

    public void add(Quote q) throws DataValidationException {
        if (q == null) throw new IllegalArgumentException("Cannot add a null Quote");
        removeQuotesForUser(q.getUser());
        add(q.getQuoteSide(BookSide.BUY));
        add(q.getQuoteSide(BookSide.SELL));
        tryTrade();
        updateMarket();
    }

    public void cancel(BookSide side, String orderId) throws DataValidationException {
        if (orderId == null) {
            throw new IllegalArgumentException("Cannot cancel with null order Id");
        }
        if (side == BookSide.BUY) {
            buySide.cancel(orderId);
        } else {
            sellSide.cancel(orderId);
        }
        updateMarket();
    }

    public TradableDTO[] removeQuotesForUser(String userName) throws DataValidationException {
        TradableDTO buyDto = buySide.removeQuotesForUser(userName);
        TradableDTO sellDto = sellSide.removeQuotesForUser(userName);
        updateMarket();
        return new TradableDTO[] { buyDto, sellDto };
    }

    public void tryTrade() throws DataValidationException {
        while (true) {
            Price topBuy = buySide.topOfBookPrice();
            Price topSell = sellSide.topOfBookPrice();
            if (topBuy == null || topSell == null) {
                break;
            }
            try {
                if (!topBuy.greaterOrEqual(topSell)) {
                    break;
                }
            } catch (InvalidPriceException e) {
                throw new RuntimeException(e);
            }

            int buyVol = buySide.topOfBookVolume();
            int sellVol = sellSide.topOfBookVolume();
            int toTrade = Math.min(buyVol, sellVol);
            Price tradePrice = topBuy;

            buySide.tradeOut(tradePrice, toTrade);
            sellSide.tradeOut(tradePrice, toTrade);
        }
    }


    private void updateMarket() {
        Price topBuy = buySide.topOfBookPrice();
        int buyVol = buySide.topOfBookVolume();
        Price topSell = sellSide.topOfBookPrice();
        int sellVol = sellSide.topOfBookVolume();


        if (topBuy == null) {
            topBuy = PriceFactory.makePrice(0);
            buyVol = 0;
        }
        if (topSell == null) {
            topSell = PriceFactory.makePrice(0);
            sellVol = 0;
        }

        CurrentMarketTracker.getInstance().updateMarket(product, topBuy, buyVol, topSell, sellVol);
    }





    public String getTopOfBookString(BookSide side) {
        Price topPrice;
        int topVolume;
        if (side == BookSide.BUY) {
            topPrice = buySide.topOfBookPrice();
            topVolume = buySide.topOfBookVolume();
        } else {
            topPrice = sellSide.topOfBookPrice();
            topVolume = sellSide.topOfBookVolume();
        }
        if (topPrice == null) {
            return "Top of " + side + " book: $0.00 x 0";
        }
        return "Top of " + side + " book: " + topPrice + " x " + topVolume;
    }

    @Override
    public String toString() {
        return "--------------------------------------------\n" +
                "Product Book: " + product + "\n" +
                buySide + "\n" +
                sellSide + "\n" +
                "--------------------------------------------\n";
    }
}












