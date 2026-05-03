package trading;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class ProductManager {
    private static ProductManager instance;
    private final Map<String, ProductBook> productBooks;

    private ProductManager() {
        productBooks = new HashMap<>();
    }

    public static ProductManager getInstance() {
        if (instance == null) {
            instance = new ProductManager();
        }
        return instance;
    }

    public void addProduct(String symbol) throws DataValidationException {
        if (symbol == null || !symbol.matches("[A-Z0-9.]{1,5}")) {
            throw new DataValidationException("Invalid product symbol: " + symbol);
        }
        if (productBooks.containsKey(symbol)) {
            return;
        }
        productBooks.put(symbol, new ProductBook(symbol));
    }

    public ProductBook getProductBook(String symbol) throws DataValidationException {
        if (symbol == null) {
            throw new DataValidationException("Product symbol is null.");
        }
        ProductBook book = productBooks.get(symbol);
        if (book == null) {
            throw new DataValidationException("Product does not exist: " + symbol);
        }
        return book;
    }

    public String getRandomProduct() throws DataValidationException {
        if (productBooks.isEmpty()) {
            throw new DataValidationException("No products available.");
        }
        Object[] keys = productBooks.keySet().toArray();
        int randomIndex = new Random().nextInt(keys.length);
        return (String) keys[randomIndex];
    }

    public TradableDTO addTradable(Tradable t) throws DataValidationException {
        if (t == null) {
            throw new DataValidationException("Tradable is null.");
        }
        ProductBook book = getProductBook(t.getProduct());
        TradableDTO dto = book.add(t);
        UserManager.getInstance().updateTradable(t.getUser(), t.makeTradableDTO());
        return dto;
    }

    public TradableDTO[] addQuote(Quote q) throws DataValidationException {
        if (q == null) {
            throw new DataValidationException("Quote is null.");
        }
        ProductBook book = getProductBook(q.getSymbol());

        book.removeQuotesForUser(q.getUser());
        TradableDTO buyDTO = book.add(q.getQuoteSide(BookSide.BUY));
        TradableDTO sellDTO = book.add(q.getQuoteSide(BookSide.SELL));
        return new TradableDTO[] { buyDTO, sellDTO };
    }

    public TradableDTO cancel(TradableDTO dto) throws DataValidationException {
        if (dto == null) {
            throw new DataValidationException("TradableDTO is null.");
        }
        ProductBook book = getProductBook(dto.product());
        book.cancel(dto.side(), dto.tradableId());
        return dto;
    }

    public TradableDTO[] cancelQuote(String symbol, String user) throws DataValidationException {
        if (symbol == null) {
            throw new DataValidationException("Product symbol is null.");
        }
        if (user == null) {
            throw new DataValidationException("User is null.");
        }
        ProductBook book = getProductBook(symbol);
        return book.removeQuotesForUser(user);
    }


    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (ProductBook pb : productBooks.values()) {
            sb.append(pb.toString());
        }
        return sb.toString();
    }

}

