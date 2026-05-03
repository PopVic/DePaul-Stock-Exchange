package trading;

import prices.Price;


//revised
public class Quote {
    private final String user;
    private final String product;
    private final QuoteSide buySide;
    private final QuoteSide sellSide;


    public Quote(String product, Price buyPrice, int buyVolume,
                 Price sellPrice, int sellVolume, String user) {

        if (user == null || !user.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Invalid user code: " + user);
        }
        if (product == null || !product.matches("[A-Z0-9.]{1,5}")) {
            throw new IllegalArgumentException("Invalid product symbol: " + product);
        }

        this.user = user;
        this.product = product;


        this.buySide = new QuoteSide(user, product, buyPrice, buyVolume, BookSide.BUY);
        this.sellSide = new QuoteSide(user, product, sellPrice, sellVolume, BookSide.SELL);
    }

    public QuoteSide getQuoteSide(BookSide side) {
        return (side == BookSide.BUY) ? buySide : sellSide;
    }

    public String getSymbol() {
        return product;
    }

    public String getUser() {
        return user;
    }

    @Override
    public String toString() {
        return "Quote for " + product + " by " + user + ":\n"
                + "BUY: " + buySide + "\nSELL: " + sellSide;
    }
}



























































