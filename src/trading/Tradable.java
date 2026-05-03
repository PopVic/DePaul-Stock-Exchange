package trading;

import prices.Price;
//revise

public interface Tradable {
    String getId();
    int getRemainingVolume();
    void setRemainingVolume(int newVol);

    int getCancelledVolume();
    void setCancelledVolume(int newVol);

    int getFilledVolume();
    void setFilledVolume(int newVol);

    Price getPrice();
    BookSide getSide();

    String getUser();
    String getProduct();
    int getOriginalVolume();

    TradableDTO makeTradableDTO();
}

