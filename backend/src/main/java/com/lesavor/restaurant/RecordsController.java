package com.lesavor.restaurant;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RecordsController {
    private final MongoStore mongoStore;

    public RecordsController(MongoStore mongoStore) {
        this.mongoStore = mongoStore;
    }

    @GetMapping("/get-orders")
    public ResponseEntity<?> orders(@RequestParam String email) {
        return emailRequired(email, () -> mongoStore.findAll("orders", "email", normalizeEmail(email))
                .stream().map(order -> exposeId(order, "cartItemId")).toList());
    }

    @GetMapping("/get-buy-orders")
    public ResponseEntity<?> purchases(@RequestParam String email) {
        return emailRequired(email, () -> mongoStore.findAll("buys", "email", normalizeEmail(email))
                .stream().map(order -> exposeId(order, "orderId")).toList());
    }

    @PostMapping("/send-orders")
    public ResponseEntity<?> addOrder(@RequestBody Map<String, Object> input) {
        String email = normalizeEmail(input.get("email"));
        if (email.isBlank()) return error("請先登入再加入購物車。");

        Map<String, Object> order = pick(input,
                "email", "dishId", "dishName", "amount", "price", "image", "check", "total");
        order.put("email", email);
        Map<String, Object> saved = mongoStore.save("orders", order);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true, "message", "已加入購物車", "order", exposeId(saved, "cartItemId")));
    }

    @PostMapping("/send-buy-orders")
    public ResponseEntity<?> addPurchase(@RequestBody Map<String, Object> input) {
        String email = normalizeEmail(input.get("email"));
        Object list = input.get("list");
        if (email.isBlank()) return error("請先登入再送出訂單。");
        if (!(list instanceof List<?> items) || items.isEmpty()) return error("訂單沒有餐點。");

        Map<String, Object> purchase = pick(input, "email", "list", "total", "code", "date");
        purchase.put("email", email);
        List<Map<String, Object>> orderItems = new ArrayList<>();
        for (Object item : items) {
            if (!(item instanceof Map<?, ?> itemData)) return error("訂單明細格式錯誤。");
            Map<String, Object> orderItem = new LinkedHashMap<>();
            for (String field : List.of("dishId", "dishName", "amount", "price", "image", "total")) {
                if (itemData.containsKey(field)) orderItem.put(field, itemData.get(field));
            }
            orderItem.put("orderItemId", new ObjectId().toHexString());
            orderItems.add(orderItem);
        }
        purchase.put("list", orderItems);
        Map<String, Object> saved = mongoStore.save("buys", purchase);
        Object rawCartItemIds = input.get("cartItemIds");
        if (rawCartItemIds instanceof List<?> cartItemIds) {
            mongoStore.deleteOwned("orders", cartItemIds, email);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "success", true, "message", "訂單已送出", "buy", exposeId(saved, "orderId")));
    }

    @PostMapping("/update-order")
    public ResponseEntity<?> updateOrder(@RequestBody Map<String, Object> input) {
        String email = normalizeEmail(input.get("email"));
        String cartItemId = Objects.toString(input.get("cartItemId"), "");
        int amount;
        try {
            amount = Integer.parseInt(Objects.toString(input.get("amount"), ""));
        } catch (NumberFormatException error) {
            return error("餐點數量格式錯誤。");
        }
        if (email.isBlank()) return error("請先登入。");
        if (!mongoStore.updateOrderAmount(cartItemId, email, amount)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "success", false, "message", "找不到購物車餐點，或數量超出範圍。"));
        }
        return ResponseEntity.ok(Map.of("success", true, "message", "餐點數量已更新"));
    }

    @PostMapping("/remove-orders")
    public ResponseEntity<?> removeOrders(@RequestBody Map<String, Object> input) {
        return removeOwned("orders", input);
    }

    @PostMapping("/remove-buy-orders")
    public ResponseEntity<?> removePurchases(@RequestBody Map<String, Object> input) {
        return removeOwned("buys", input);
    }

    private ResponseEntity<?> removeOwned(String collection, Map<String, Object> input) {
        String email = normalizeEmail(input.get("email"));
        String idField = collection.equals("orders") ? "cartItemIds" : "orderIds";
        Object rawIds = input.get(idField);
        if (email.isBlank()) return error("請先登入。");
        if (!(rawIds instanceof List<?> ids)) return error("刪除清單格式錯誤。");
        mongoStore.deleteOwned(collection, ids, email);
        return ResponseEntity.ok(Map.of("success", true, "message", "已刪除"));
    }

    private ResponseEntity<?> emailRequired(String email, java.util.function.Supplier<List<Map<String, Object>>> query) {
        if (email == null || email.isBlank()) return error("缺少使用者 E-mail。");
        return ResponseEntity.ok(query.get());
    }

    private ResponseEntity<Map<String, Object>> error(String message) {
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", message));
    }

    private Map<String, Object> pick(Map<String, Object> input, String... fields) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String field : fields) {
            if (input.containsKey(field)) result.put(field, input.get(field));
        }
        return result;
    }

    private Map<String, Object> exposeId(Map<String, Object> record, String fieldName) {
        Map<String, Object> result = new LinkedHashMap<>(record);
        Object id = result.remove("_id");
        result.put(fieldName, id);
        return result;
    }

    private String normalizeEmail(Object value) {
        return Objects.toString(value, "").trim().toLowerCase(Locale.ROOT);
    }
}
