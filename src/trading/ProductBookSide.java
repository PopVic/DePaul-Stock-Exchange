package trading;

import prices.InvalidPriceException;
import prices.Price;

import java.util.*;


public class ProductBookSide {
    private final BookSide side;
    private final TreeMap<Price, ArrayList<Tradable>> bookEntries;

    public ProductBookSide(BookSide side) {
        if (side == null) {
            throw new IllegalArgumentException("BookSide cannot be null");
        }
        this.side = side;


        Comparator<Price> comparator = Comparator.naturalOrder();
        if (side == BookSide.BUY) {
            comparator = comparator.reversed();
        }
        bookEntries = new TreeMap<>(comparator);
    }


    public TradableDTO add(Tradable t) throws DataValidationException {
        if (t == null) {
            throw new IllegalArgumentException("Cannot add a null Tradable");
        }
        bookEntries.computeIfAbsent(t.getPrice(), _ -> new ArrayList<>()).add(t);
        UserManager.getInstance().updateTradable(t.getUser(), t.makeTradableDTO());


        return t.makeTradableDTO();
    }


    public TradableDTO cancel(String tradableId) throws DataValidationException {
        if (tradableId == null) {
            throw new IllegalArgumentException("Tradable ID cannot be null");
        }

        for (Map.Entry<Price, ArrayList<Tradable>> entry : bookEntries.entrySet()) {
            ArrayList<Tradable> list = entry.getValue();
            Iterator<Tradable> it = list.iterator();

            while (it.hasNext()) {
                Tradable t = it.next();
                if (t.getId().equals(tradableId)) {


                    int rem = t.getRemainingVolume();
                    t.setCancelledVolume(t.getCancelledVolume() + rem);
                    t.setRemainingVolume(0);
                    UserManager.getInstance().updateTradable(t.getUser(), t.makeTradableDTO());


                    it.remove();
                    if (list.isEmpty()) {
                        bookEntries.remove(entry.getKey());
                    }
                    return t.makeTradableDTO();
                }
            }
        }
        return null;
    }


    public TradableDTO removeQuotesForUser(String userName) throws DataValidationException {
        if (userName == null) {
            throw new IllegalArgumentException("User name cannot be null");
        }

        TradableDTO firstCanceled = null;
        Iterator<Map.Entry<Price, ArrayList<Tradable>>> mapIt = bookEntries.entrySet().iterator();

        while (mapIt.hasNext()) {
            Map.Entry<Price, ArrayList<Tradable>> entry = mapIt.next();
            ArrayList<Tradable> list = entry.getValue();

            Iterator<Tradable> listIt = list.iterator();
            while (listIt.hasNext()) {
                Tradable t = listIt.next();
                if (t.getUser().equals(userName)) {


                    int rem = t.getRemainingVolume();
                    t.setCancelledVolume(t.getCancelledVolume() + rem);
                    t.setRemainingVolume(0);
                    UserManager.getInstance().updateTradable(t.getUser(), t.makeTradableDTO());

                    if (firstCanceled == null) {
                        firstCanceled = t.makeTradableDTO();
                    }
                    listIt.remove();
                }
            }

            if (list.isEmpty()) {
                mapIt.remove();
            }
        }
        return firstCanceled;
    }

    public Price topOfBookPrice() {
        if (bookEntries.isEmpty()) {
            return null;
        }
        return bookEntries.firstKey();
    }

    public int topOfBookVolume() {
        if (bookEntries.isEmpty()) {
            return 0;
        }
        return bookEntries.firstEntry().getValue()
                .stream()
                .mapToInt(Tradable::getRemainingVolume)
                .sum();
    }





    public void tradeOut(Price p, int volToTrade) throws DataValidationException {
        if (volToTrade <= 0) return;
        if (bookEntries.isEmpty()) return;


        Price bestPrice = bookEntries.firstKey();
        try {
            boolean isMatch = (side == BookSide.BUY)
                    ? bestPrice.greaterOrEqual(p)
                    : bestPrice.lessOrEqual(p);
            if (!isMatch) {
                return;
            }
        } catch (InvalidPriceException e) {
            throw new RuntimeException(e);
        }

        ArrayList<Tradable> list = bookEntries.get(bestPrice);
        if (list == null || list.isEmpty()) return;

        int totalVolAtPrice = list.stream().mapToInt(Tradable::getRemainingVolume).sum();
        if (totalVolAtPrice == 0) return;

        if (volToTrade >= totalVolAtPrice) {
            for (Tradable t : list) {
                int rv = t.getRemainingVolume();
                if (rv > 0) {
                    t.setFilledVolume(t.getFilledVolume() + rv);
                    t.setRemainingVolume(0);

                    System.out.println("FULL FILL: (" + side + " " + rv + ") " + t);
                    UserManager.getInstance().updateTradable(t.getUser(), t.makeTradableDTO());
                }
            }
            bookEntries.remove(bestPrice);
            return;
        }


        int remainder = volToTrade;
        int runningTotalVol = totalVolAtPrice;

        for (Tradable t : list) {
            if (remainder <= 0) break;

            int rv = t.getRemainingVolume();
            if (rv <= 0) continue;


            double fraction = (double) rv / runningTotalVol;
            int toFill = (int) Math.ceil(remainder * fraction);


            if (toFill > rv) {
                toFill = rv;
            }
            if (toFill > remainder) {
                toFill = remainder;
            }


            t.setFilledVolume(t.getFilledVolume() + toFill);
            t.setRemainingVolume(rv - toFill);

            if (t.getRemainingVolume() == 0) {
                System.out.println("FULL FILL: (" + side + " " + toFill + ") " + t);
            } else {
                System.out.println("PARTIAL FILL: (" + side + " " + toFill + ") " + t);
            }
            UserManager.getInstance().updateTradable(t.getUser(), t.makeTradableDTO());

            remainder -= toFill;

            runningTotalVol -= rv;
        }


        list.removeIf(t -> t.getRemainingVolume() == 0);


        if (list.isEmpty()) {
            bookEntries.remove(bestPrice);
        }
    }

    @Override
    public String toString() {
        StringBuilder str = new StringBuilder("Side: ").append(side).append("\n");
        if (bookEntries.isEmpty()) {
            str.append("\t<Empty>");
            return str.toString();
        }
        for (Map.Entry<Price, ArrayList<Tradable>> entry : bookEntries.entrySet()) {
            Price price = entry.getKey();
            ArrayList<Tradable> tradables = entry.getValue();
            str.append("\t").append(price).append(":\n");
            for (Tradable t : tradables) {
                str.append("\t\t").append(t).append("\n");
            }
        }
        return str.toString();
    }
}
