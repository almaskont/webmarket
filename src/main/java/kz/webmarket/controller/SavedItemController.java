package kz.webmarket.controller;

import kz.webmarket.dto.SavedItemResponse;
import kz.webmarket.model.User;
import kz.webmarket.service.SavedItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class SavedItemController {

    private final SavedItemService savedItemService;

    @GetMapping
    public List<SavedItemResponse> getSavedItems(Authentication auth) {
        return savedItemService.getSavedItems(((User) auth.getPrincipal()).getId());
    }

    @PostMapping("/{productId}")
    public SavedItemResponse saveItem(@PathVariable Long productId, Authentication auth) {
        return savedItemService.saveItem(((User) auth.getPrincipal()).getId(), productId);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeSavedItem(@PathVariable Long productId, Authentication auth) {
        savedItemService.removeSavedItem(((User) auth.getPrincipal()).getId(), productId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{productId}/check")
    public Map<String, Boolean> checkSaved(@PathVariable Long productId, Authentication auth) {
        boolean saved = savedItemService.isItemSaved(((User) auth.getPrincipal()).getId(), productId);
        return Map.of("saved", saved);
    }
}
