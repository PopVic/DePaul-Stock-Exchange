package trading;

import prices.Price;
import java.util.Objects;

public class Order implements Tradable {
    private String user;
    private String product;
    private Price price;
    private BookSide side;
    private int originalVolume;
    private int remainingVolume;
    private int cancelledVolume;
    private int filledVolume;
    private final String id;

    public Order(String user, String product, Price price, int originalVolume, BookSide side) {
        setUser(user);
        setProduct(product);
        setPrice(price);
        setSide(side);
        setOriginalVolume(originalVolume);
        this.remainingVolume = this.originalVolume;
        this.cancelledVolume = 0;
        this.filledVolume = 0;
        this.id = this.user + this.product + this.price + System.nanoTime();
    }

    private void setUser(String user) {
        if (user == null || !user.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Invalid user code: " + user);
        }
        this.user = user;
    }

    private void setProduct(String product) {
        if (product == null || !product.matches("[A-Z0-9.]{1,5}")) {
            throw new IllegalArgumentException("Invalid product symbol: " + product);
        }
        this.product = product;
    }

    private void setPrice(Price price) {
        this.price = Objects.requireNonNull(price, "Price cannot be null");
    }

    private void setSide(BookSide side) {
        if (side == null) {
            throw new IllegalArgumentException("BookSide cannot be null");
        }
        this.side = side;
    }

    private void setOriginalVolume(int volume) {
        if (volume <= 0 || volume >= 10000) {
            throw new IllegalArgumentException("Invalid original volume: " + volume);
        }
        this.originalVolume = volume;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public int getRemainingVolume() {
        return remainingVolume;
    }

    @Override
    public void setRemainingVolume(int newVol) {
        if (newVol < 0) {
            throw new IllegalArgumentException("Remaining volume cannot be negative");
        }
        this.remainingVolume = newVol;
    }

    @Override
    public int getCancelledVolume() {
        return cancelledVolume;
    }

    @Override
    public void setCancelledVolume(int newVol) {
        if (newVol < 0) {
            throw new IllegalArgumentException("Cancelled volume cannot be negative");
        }
        this.cancelledVolume = newVol;
    }

    @Override
    public int getFilledVolume() {
        return filledVolume;
    }

    @Override
    public void setFilledVolume(int newVol) {
        if (newVol < 0) {
            throw new IllegalArgumentException("Filled volume cannot be negative");
        }
        this.filledVolume = newVol;
    }

    @Override
    public Price getPrice() {
        return price;
    }

    @Override
    public BookSide getSide() {
        return side;
    }

    @Override
    public String getUser() {
        return user;
    }

    @Override
    public String getProduct() {
        return product;
    }

    @Override
    public int getOriginalVolume() {
        return originalVolume;
    }

    @Override
    public TradableDTO makeTradableDTO() {
        return new TradableDTO(this);
    }

    @Override
    public String toString() {
        return String.format("%s  %s side order for %s: Price: %s, Orig Vol: %4d, Rem Vol: %4d, Fill Vol: %4d, Cxl'd Vol: %4d, ID: %s",
                user, side, product, price, originalVolume, remainingVolume, filledVolume, cancelledVolume, id);
    }
}












