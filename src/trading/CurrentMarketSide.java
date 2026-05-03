package trading;

import prices.Price;
import prices.PriceFactory;

public class CurrentMarketSide {
    private final Price price;
    private final int volume;

    public CurrentMarketSide(Price price, int volume) {

        this.price = (price != null) ? price : PriceFactory.makePrice(0);
        this.volume = volume;
    }

    public Price getPrice() {
        return price;
    }

    public int getVolume() {
        return volume;
    }

    @Override
    public String toString() {
        return STR."\{price.toString()}x\{volume}";
    }
}

