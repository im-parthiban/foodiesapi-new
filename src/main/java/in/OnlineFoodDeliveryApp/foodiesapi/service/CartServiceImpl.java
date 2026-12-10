package in.OnlineFoodDeliveryApp.foodiesapi.service;

import in.OnlineFoodDeliveryApp.foodiesapi.entity.CartEntity;
import in.OnlineFoodDeliveryApp.foodiesapi.io.CartRequest;
import in.OnlineFoodDeliveryApp.foodiesapi.io.CartResponse;
import in.OnlineFoodDeliveryApp.foodiesapi.repository.CartRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@AllArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserService userService;

    @Override
    public CartResponse addToCart(CartRequest request) {
        String loggedInUserId = userService.findByUserId();
        Optional<CartEntity> cartOptional = cartRepository.findByUserId(loggedInUserId);
        CartEntity cart = cartOptional.orElseGet(() -> new CartEntity(loggedInUserId, new HashMap<>()));

        Map<String, Integer> cartItems = cart.getItems();
        if (cartItems == null) {
            cartItems = new HashMap<>();
        }
        cartItems.put(request.getFoodId(), cartItems.getOrDefault(request.getFoodId(), 0) + 1);
        cart.setItems(cartItems);

        cart = cartRepository.save(cart);
        return convertToResponse(cart);
    }

    @Override
    public CartResponse getCart() {
        String loggedInUserId = userService.findByUserId();
        CartEntity entity = cartRepository.findByUserId(loggedInUserId)
                .orElseGet(() -> new CartEntity(null, loggedInUserId, new HashMap<>()));
        return convertToResponse(entity);
    }

    @Override
    public void clearCart() {
        String loggedInUserId = userService.findByUserId();
        cartRepository.deleteByUserId(loggedInUserId);
    }

    @Override
    public CartResponse removeFromCart(CartRequest cartRequest) {
        String loggedInUserId = userService.findByUserId();

        Optional<CartEntity> cartOptional = cartRepository.findByUserId(loggedInUserId);
        if (cartOptional.isEmpty()) {
            return convertToResponse(new CartEntity(null, loggedInUserId, new HashMap<>()));
        }

        CartEntity entity = cartOptional.get();
        Map<String, Integer> cartItems = entity.getItems();
        if (cartItems == null) {
            cartItems = new HashMap<>();
            entity.setItems(cartItems);
        }

        String foodId = cartRequest.getFoodId();
        if (cartItems.containsKey(foodId)) {
            int currentQty = cartItems.get(foodId);
            if (currentQty > 1) {
                cartItems.put(foodId, currentQty - 1);
            } else {
                cartItems.remove(foodId);
            }
            entity = cartRepository.save(entity);
        }
        return convertToResponse(entity);
    }

    private CartResponse convertToResponse(CartEntity cartEntity) {
        Map<String, Integer> items = cartEntity.getItems() != null
                ? cartEntity.getItems()
                : new HashMap<>();
        return CartResponse.builder()
                .id(cartEntity.getId())
                .userId(cartEntity.getUserId())
                .items(items)
                .build();
    }
}