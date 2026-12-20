package com.gskart.cart.controllers;

import com.gskart.cart.DTOs.requests.CartRequest;
import com.gskart.cart.DTOs.requests.ContactRequest;
import com.gskart.cart.DTOs.requests.ContactType;
import com.gskart.cart.DTOs.response.CartResponse;
import com.gskart.cart.data.entities.Contact;
import com.gskart.cart.data.entities.ProductItem;
import com.gskart.cart.exceptions.CartNotFoundException;
import com.gskart.cart.exceptions.DeleteCartException;
import com.gskart.cart.exceptions.UpdateCartException;
import com.gskart.cart.mappers.CartMapper;
import com.gskart.cart.redis.entities.Cart;
import com.gskart.cart.services.ICartService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/carts")
public class CartController {
    private final ICartService cartService;
    private final CartMapper cartMapper;

    public CartController(ICartService cartService, CartMapper cartMapper) {
        this.cartService = cartService;
        this.cartMapper = cartMapper;
    }

    @PostMapping("")
    public ResponseEntity<CartResponse> addCart(@RequestBody CartRequest cartRequest) {
        if(cartRequest == null || cartRequest.getProductItems() == null || cartRequest.getProductItems().isEmpty()) {
            log.warn("Cart request is not as expected.");
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Cart cart = cartMapper.cartRequestToCart(cartRequest);
        Cart savedCart = cartService.addNewCart(cart);
        return ResponseEntity.ok(cartMapper.cartToCartResponse(savedCart));
    }

    @GetMapping("/{cartId}")
    public ResponseEntity<CartResponse> getCart(@PathVariable String cartId) throws CartNotFoundException {
        Cart cart = cartService.getCartById(cartId);
        return ResponseEntity.ok(cartMapper.cartToCartResponse(cart));
    }

    @GetMapping("/active")
    public ResponseEntity<CartResponse> getActiveCart() {
        Cart cart = null;
        try {
            cart = cartService.getOpenCartForCurrentUser();
            if(cart == null) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return ResponseEntity.ok(cartMapper.cartToCartResponse(cart));
        } catch (CartNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }

    }

    @PutMapping("/{cartId}/products")
    public ResponseEntity<Boolean> updateProductsInCart(@PathVariable String cartId, @RequestBody List<ProductItem> productItemList) throws CartNotFoundException {
        boolean productAdded = cartService.updateProductsInCart(cartId, productItemList);
        return ResponseEntity.ok(productAdded);
    }

    @DeleteMapping("/{cartId}/products")
    public ResponseEntity<Boolean> deleteProductsInCart(@PathVariable String cartId, @RequestBody List<Integer> productIdList) throws CartNotFoundException {
        boolean isDeleteSucceeded = cartService.deleteProductsFromCart(cartId, productIdList);
        return ResponseEntity.ok(isDeleteSucceeded);
    }

    @PutMapping("/{cartId}/contacts")
    public ResponseEntity<Boolean> updateContact(@PathVariable String cartId, @RequestBody ContactRequest contactRequest) throws CartNotFoundException, UpdateCartException {
        Contact contact = cartMapper.contactRequestToContact(contactRequest);
        cartService.updateDeliveryContact(cartId, contactRequest.getDeliveryDetailId(), contact, contactRequest.getContactType());
        return ResponseEntity.ok(true);
    }

    @DeleteMapping("/{cartId}/contacts")
    public ResponseEntity<Boolean> deleteContact(@PathVariable String cartId, Short deliveryDetailId, Short contactId, @RequestParam ContactType contactType) throws CartNotFoundException, UpdateCartException, DeleteCartException {
        cartService.deleteContact(cartId, deliveryDetailId, contactId, contactType);
        return ResponseEntity.ok(true);
    }

    @PutMapping("/{cartId}/checkout")
    public ResponseEntity<String> checkoutCart(@PathVariable String cartId) throws CartNotFoundException, UpdateCartException {
        cartService.checkout(cartId);
        return ResponseEntity.ok(String.format("Cart %s checked out successfully",cartId));
    }
}
