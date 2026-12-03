package com.pricekhoj.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.pricekhoj.domain.Dtos.BasketOption;
import com.pricekhoj.domain.Dtos.Offer;
import com.pricekhoj.domain.Dtos.Product;
import com.pricekhoj.domain.Dtos.ProviderStatus;
import com.pricekhoj.domain.Dtos.Quantity;
import com.pricekhoj.domain.Dtos.SearchResponse;

@Service
public class ProductService {
    @Value("${pricekhoj.demo.enabled:false}") private boolean demoEnabled;

    public SearchResponse search(String query, String location) {
        String normalized = normalize(query);
        List<Product> products = demoEnabled ? findDemoProducts(normalized) : List.of();
        String dataSource = demoEnabled ? "DEVELOPMENT_FIXTURE" : "NONE";
        String status = !demoEnabled ? "NO_AUTHORIZED_PROVIDER_DATA"
            : products.isEmpty() ? "NO_DEMO_MATCHES" : "DEMO_RESULTS";
        String statusMessage = !demoEnabled
            ? "No authorized provider integration is configured. Prices, stock, and delivery estimates are unavailable."
            : products.isEmpty() ? "No products in the development sample catalog match this search."
            : "Results contain development fixtures, not live marketplace data.";
        return new SearchResponse(demoEnabled, query, normalized, products.size(), products,
            location == null || location.isBlank() ? "Location not set — availability unverified" : location,
            dataSource, status, statusMessage);
    }

    public Optional<Product> product(String id) {
        if (!demoEnabled) return Optional.empty();
        return catalog().stream().filter(p -> p.id().equals(id)).findFirst();
    }

    public List<String> suggestions(String query) {
        if (!demoEnabled) return List.of();
        String normalized = normalize(query);
        return List.of("Mustard oil 1 litre", "Sarso ka tel", "Milk 1 litre", "Apples 1 kg",
                "Basmati rice 1 kg", "Men’s shirt", "Smartphone 128 GB", "Kitchen utensil")
            .stream()
            .filter(value -> normalized.isEmpty() || normalize(value).contains(normalized)
                || normalized.contains(normalize(value)))
            .limit(6)
            .toList();
    }

    public List<BasketOption> basketComparison() {
        if (!demoEnabled) return List.of();
        BigDecimal subtotal = new BigDecimal("522.00");
        return List.of(
            new BasketOption("single", "Blinkit", subtotal, new BigDecimal("20.00"),
                subtotal.add(new BigDecimal("20.00")), false,
                List.of("Apples — location-dependent availability"), true),
            new BasketOption("split", "Mixed platforms", subtotal, new BigDecimal("60.00"),
                subtotal.add(new BigDecimal("60.00")), false,
                List.of("Delivery fees vary by delivery area"), true));
    }

    private List<Product> findDemoProducts(String normalized) {
        List<Product> products = catalog().stream().filter(p -> matches(normalized, p)).toList();
        if (products.isEmpty()) products = catalog().stream().filter(p -> broadMatches(normalized, p)).toList();
        return products;
    }

    public String normalize(String q) {
        String n = q == null ? "" : q.toLowerCase(Locale.ROOT).trim();
        n = n.replace("sarso ka tel", "mustard oil").replace("सरसों का तेल", "mustard oil")
             .replace("दूध", "milk").replaceAll("[^a-z0-9+ .%-]", " ").replaceAll("\\s+", " ").trim();
        return n;
    }

    private boolean matches(String q, Product p) {
        return (p.name()+" "+p.brand()+" "+p.category()+" "+p.variant()).toLowerCase(Locale.ROOT).contains(q)
            || q.contains(p.name().toLowerCase(Locale.ROOT));
    }
    private boolean broadMatches(String q, Product p) {
        String[] terms=q.split(" ");
        for(String t:terms) if(t.length()>2 && (p.name()+" "+p.category()+" "+p.brand()).toLowerCase(Locale.ROOT).contains(t)) return true;
        return false;
    }

    public BigDecimal unitPrice(BigDecimal price, BigDecimal amount, String unit) {
        if(price==null || amount==null || amount.signum()==0) return null;
        if(unit.endsWith("ml") || unit.equals("l") || unit.equals("litre")) {
            BigDecimal litres = unit.startsWith("ml") ? amount.divide(BigDecimal.valueOf(1000),6,RoundingMode.HALF_UP) : amount;
            return price.divide(litres,2,RoundingMode.HALF_UP);
        }
        if(unit.endsWith("g") || unit.equals("kg")) {
            BigDecimal kg = unit.endsWith("mg") ? null : (unit.startsWith("g") ? amount.divide(BigDecimal.valueOf(1000),6,RoundingMode.HALF_UP) : amount);
            if(kg==null) return null;
            return price.divide(kg,2,RoundingMode.HALF_UP);
        }
        return price.divide(amount,2,RoundingMode.HALF_UP);
    }

    private List<Product> catalog() {
        Instant now=Instant.now();
        String enc = URLEncoder.encode("mustard oil", StandardCharsets.UTF_8);
        Offer mustard500=offer("o1","Amazon India","Fortune Kachi Ghani Mustard Oil","Fortune","Bottle",500,"ml",new BigDecimal("95.00"),new BigDecimal("110.00"),now,100);
        Offer mustard1=offer("o2","BigBasket / BB Now","Fortune Kachi Ghani Mustard Oil","Fortune","Bottle",1,"l",new BigDecimal("180.00"),new BigDecimal("210.00"),now.minusSeconds(480),100);
        Offer patanjali=offer("o3","Blinkit","Patanjali Kachi Ghani Sarson Tel","Patanjali","Bottle",1,"l",new BigDecimal("175.00"),new BigDecimal("195.00"),now.minusSeconds(120),96);
        Offer external=offerSearch("o4","Flipkart","Fortune mustard oil search","Fortune","Bottle",1,"l","https://www.flipkart.com/search?q="+enc,now.minusSeconds(3600));
        Product mustard=new Product("p-mustard","Fortune Kachi Ghani Mustard Oil","Fortune","Cooking Oil","",new Quantity(new BigDecimal("1"),"l"),"Bottle","Cold-pressed mustard oil",List.of(mustard1,mustard500,patanjali,external));
        Product milk=new Product("p-milk","Amul Gold Full Cream Milk","Amul","Dairy","",new Quantity(new BigDecimal("1"),"l"),"Pack","Full cream milk",List.of(offer("o5","Blinkit","Amul Gold 1 L","Amul","Carton",1,"l",new BigDecimal("67.00"),new BigDecimal("68.00"),now,100)));
        Product apple=new Product("p-apples","Royal Gala Apples","Fresh Grade","Fresh produce","",new Quantity(new BigDecimal("1"),"kg"),"Loose","Fresh apples",List.of(offer("o6","BigBasket / BB Now","Royal Gala Apples 1 kg","Fresh Grade","Loose",1,"kg",new BigDecimal("180.00"),new BigDecimal("220.00"),now.minusSeconds(300),98)));
        Product rice=new Product("p-rice","India Gate Classic Basmati Rice","India Gate","Staples","",new Quantity(new BigDecimal("1"),"kg"),"Bag","Extra long grain rice",List.of(offer("o7","Amazon India","India Gate Basmati Rice 1 kg","India Gate","Bag",1,"kg",new BigDecimal("145.00"),new BigDecimal("180.00"),now.minusSeconds(900),99)));
        Product shirt=new Product("p-shirt","Cotton Men’s Casual Shirt","Retail Brand","Fashion","",new Quantity(new BigDecimal("1"),"piece"),"Men · Blue · M","Regular fit shirt",List.of(offer("o8","Myntra","Men’s Blue Casual Shirt M","Retail Brand","Men · Blue · M",1,"piece",new BigDecimal("899.00"),new BigDecimal("1999.00"),now.minusSeconds(1800),100)));
        Product phone=new Product("p-phone","Samsung Galaxy A Series 128 GB","Samsung","Electronics","",new Quantity(new BigDecimal("1"),"piece"),"128 GB","128 GB storage",List.of(offer("o9","Flipkart","Samsung Galaxy A Series 128 GB","Samsung","128 GB",1,"piece",new BigDecimal("24999.00"),new BigDecimal("27999.00"),now.minusSeconds(600),100)));
        Product utensil=new Product("p-utensil","Prestige Stainless Steel Kadhai","Prestige","Kitchen","",new Quantity(new BigDecimal("1"),"piece"),"24 cm","Stainless steel",List.of(offer("o10","Amazon India","Prestige 24 cm Stainless Steel Kadhai","Prestige","24 cm",1,"piece",new BigDecimal("1299.00"),new BigDecimal("1499.00"),now.minusSeconds(1200),100)));
        return List.of(mustard,milk,apple,rice,shirt,phone,utensil);
    }

    private Offer offer(String id,String platform,String title,String brand,String variant,int amount,String unit,BigDecimal price,BigDecimal mrp,Instant updated,int confidence) {
        BigDecimal fee = platform.contains("Blinkit") || platform.contains("Zepto") ? new BigDecimal("20.00") : null;
        BigDecimal total = fee==null ? null : price.add(fee);
        String unitLabel=unit.equals("ml")||unit.equals("l") ? "₹/litre" : (unit.equals("g")||unit.equals("kg") ? "₹/kg" : "₹/piece");
        Quantity q=new Quantity(new BigDecimal(amount),unit);
        BigDecimal normalized=unitPrice(price,q.amount(),unit);
        String link = platform.startsWith("Amazon")?"https://www.amazon.in/s?k="+URLEncoder.encode(title,StandardCharsets.UTF_8):"https://www.google.com/search?q="+URLEncoder.encode(title+" "+platform,StandardCharsets.UTF_8);
        String status = updated.isBefore(Instant.now().minusSeconds(7200)) ? "STALE_DEMO" : "DEMO";
        return new Offer(id,platform,title,brand,variant,q,price,mrp,fee,null,total,normalized,unitLabel,"Available","30–60 min",link,status,updated,confidence,"Search on "+platform);
    }

    private Offer offerSearch(String id,String platform,String title,String brand,String variant,int amount,String unit,String url,Instant updated) {
        Quantity q=new Quantity(new BigDecimal(amount),unit);
        return new Offer(id,platform,title,brand,variant,q,null,null,null,null,null,null,unit.equals("l")?"₹/litre":"₹/piece","Location dependent","Search required",url,"DEMO_EXTERNAL_SEARCH_ONLY",updated,100,"Search on "+platform);
    }

    public List<ProviderStatus> providers() {
        Instant now=Instant.now();
        List<ProviderStatus> statuses = new java.util.ArrayList<>(List.of(
            new ProviderStatus("amazon","Amazon India","EXTERNAL_SEARCH_ONLY","External product search only",null,"No authorized feed or credentials configured"),
            new ProviderStatus("flipkart","Flipkart","EXTERNAL_SEARCH_ONLY","External product search only",null,"No authorized affiliate feed configured"),
            new ProviderStatus("blinkit","Blinkit","EXTERNAL_SEARCH_ONLY","External product search only",null,"No authorized API configured"),
            new ProviderStatus("zepto","Zepto","INTEGRATION_UNAVAILABLE","Partner access required",null,"No authorized API configured"),
            new ProviderStatus("instamart","Swiggy Instamart","INTEGRATION_UNAVAILABLE","Partner access required",null,"No authorized API configured"),
            new ProviderStatus("myntra","Myntra","EXTERNAL_SEARCH_ONLY","External product search only",null,"No authorized feed configured"),
            new ProviderStatus("ajio","AJIO","EXTERNAL_SEARCH_ONLY","External product search only",null,"No authorized feed configured"),
            new ProviderStatus("jiomart","JioMart","EXTERNAL_SEARCH_ONLY","External product search only",null,"No authorized feed configured"),
            new ProviderStatus("bigbasket","BigBasket / BB Now","EXTERNAL_SEARCH_ONLY","External product search only",null,"No authorized feed configured")
        ));
        if (demoEnabled) {
            statuses.add(new ProviderStatus("demo","Development Fixture Provider","DEMO",
                "Clearly labeled sample catalog and observations",now,null));
        }
        return List.copyOf(statuses);
    }
}
