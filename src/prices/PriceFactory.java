package prices;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class PriceFactory {
    private static final Map<Integer, Price> priceCache = new ConcurrentHashMap<>();

    public static Price makePrice(int value) {
        if (!priceCache.containsKey(value)) {
            priceCache.put(value, new Price(value));
        }
        return priceCache.get(value);
    }

    public static Price makePrice(String stringValueIn) throws InvalidPriceException {
        if (stringValueIn.isEmpty()) {
            throw new InvalidPriceException("Invalid Price String value.");
        }
        String newStr = stringValueIn.replace("$", "").replace(",", "").trim();
        boolean isNegative = false;
        if (newStr.startsWith("-")) {
            isNegative = true;
            newStr = newStr.substring(1);
        }
        String[] splittingArray = newStr.split("\\.");
        if (splittingArray.length > 2) {
            throw new InvalidPriceException("Invalid price String value: " + stringValueIn);
        }
        int dollars = 0;
        int cents = 0;
        try {
            if (!splittingArray[0].isEmpty()) {
                dollars = Integer.parseInt(splittingArray[0]);
            }
            if (splittingArray.length == 2) {
                if (splittingArray[1].length() != 2) {
                    throw new InvalidPriceException("Invalid price String value: " + stringValueIn);
                }
                cents = Integer.parseInt(splittingArray[1]);
            }
        } catch (NumberFormatException e) {
            throw new InvalidPriceException("Invalid price String value: " + stringValueIn);
        }
        int totalCents = (dollars * 100) + cents;
        if (isNegative) {
            totalCents *= -1;
        }
        return makePrice(totalCents);
    }
}



