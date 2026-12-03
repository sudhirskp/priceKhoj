package com.pricekhoj.api;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pricekhoj.domain.Dtos.*;
import com.pricekhoj.domain.Dtos.Alert;
import com.pricekhoj.domain.Dtos.BasketOption;
import com.pricekhoj.domain.Dtos.Offer;
import com.pricekhoj.domain.Dtos.Product;
import com.pricekhoj.domain.Dtos.ProviderStatus;
import com.pricekhoj.domain.Dtos.SearchResponse;
import com.pricekhoj.domain.Dtos.ShoppingListItem;
import com.pricekhoj.domain.Dtos.WatchlistItem;
import com.pricekhoj.service.ProductService;

import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/v1")
public class ApiController {
    private final ProductService products;
    private final Map<String,WatchlistItem> watchlist=new ConcurrentHashMap<>();
    private final Map<String,ShoppingListItem> shoppingList=new ConcurrentHashMap<>();
    private final Map<String,Alert> alerts=new ConcurrentHashMap<>();

    public ApiController(ProductService products){this.products=products;}

    @GetMapping("/products/search")
    public SearchResponse search(@RequestParam @NotBlank String q,@RequestParam(required=false) String location){
        return products.search(q,location);
    }
    @GetMapping("/products/suggestions")
    public Map<String,List<String>> suggestions(@RequestParam(defaultValue="") String q){
        String n=products.normalize(q);
        List<String> all=List.of("Mustard oil 1 litre","Sarso ka tel","Milk 1 litre","Apples 1 kg","Basmati rice 1 kg","Men’s shirt","Smartphone 128 GB","Kitchen utensil");
        List<String> out=new ArrayList<>(all.stream().filter(s->n.isEmpty()||s.toLowerCase(Locale.ROOT).contains(n)||n.contains(s.toLowerCase(Locale.ROOT))).limit(6).toList());
        return Map.of("suggestions",out);
    }
    @GetMapping("/products/{id}")
    public ResponseEntity<Product> detail(@PathVariable String id){return products.product(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
    @GetMapping("/products/{id}/offers")
    public ResponseEntity<?> offers(@PathVariable String id,@RequestParam(defaultValue="total") String sort){
        return products.product(id).map(p->{
            List<Offer> list=new ArrayList<>(p.offers());
            if(sort.equals("unit")) list.sort(Comparator.comparing(o->o.unitPrice()==null?new BigDecimal(Integer.MAX_VALUE):o.unitPrice()));
            else if(sort.equals("updated")) list.sort(Comparator.comparing(Offer::updatedAt).reversed());
            else list.sort(Comparator.comparing(o->o.estimatedTotal()==null?new BigDecimal(Integer.MAX_VALUE):o.estimatedTotal()));
            return ResponseEntity.ok(Map.of("offers",list));
        }).orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/providers") public List<ProviderStatus> providers(){return products.providers();}
    @PostMapping("/watchlist/items") public WatchlistItem addWatchlist(@RequestBody Map<String,String> body){
        String pid=body.get("productId"); String name=products.product(pid).map(Product::name).orElse("Unknown product");
        String brand=products.product(pid).map(Product::brand).orElse("");
        WatchlistItem item=new WatchlistItem(UUID.randomUUID().toString(),pid,name,brand);watchlist.put(item.id(),item);return item;
    }
    @GetMapping("/watchlist/items") public Collection<WatchlistItem> getWatchlist(){return watchlist.values();}
    @DeleteMapping("/watchlist/items/{id}") public ResponseEntity<Void> removeWatchlist(@PathVariable String id){watchlist.remove(id);return ResponseEntity.noContent().build();}
    @PostMapping("/alerts") public Alert addAlert(@RequestBody Map<String,Object> body){
        String pid=String.valueOf(body.get("productId")); BigDecimal target=new BigDecimal(String.valueOf(body.get("targetPrice")));
        Alert a=new Alert(UUID.randomUUID().toString(),pid,target,true);alerts.put(a.id(),a);return a;
    }
    @GetMapping("/alerts") public Collection<Alert> getAlerts(){return alerts.values();}
    @PostMapping("/shopping-lists/{name}/items") public ShoppingListItem addList(@PathVariable String name,@RequestBody Map<String,Object> body){
        String pid=String.valueOf(body.get("productId")); int qty=body.get("quantity") instanceof Number n?n.intValue():1;
        String preferred=String.valueOf(body.getOrDefault("preferredBrand",""));
        ShoppingListItem item=new ShoppingListItem(UUID.randomUUID().toString(),pid,products.product(pid).map(Product::name).orElse("Unknown product"),qty,preferred);shoppingList.put(item.id(),item);return item;
    }
    @GetMapping("/shopping-lists") public Collection<ShoppingListItem> getLists(){return shoppingList.values();}
    @PostMapping("/basket/compare") public List<BasketOption> basket(@RequestBody(required=false) Map<String,Object> body){
        BigDecimal subtotal=new BigDecimal("522.00");
        return List.of(new BasketOption("single","Blinkit",subtotal,new BigDecimal("20.00"),subtotal.add(new BigDecimal("20.00")),false,List.of("Apples — location-dependent availability")),new BasketOption("split","Mixed platforms",subtotal,new BigDecimal("60.00"),subtotal.add(new BigDecimal("60.00")),false,List.of("Delivery fees vary by delivery area")));
    }
}
