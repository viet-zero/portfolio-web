package com.portfolio.marketplace;

import com.portfolio.entity.User;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MarketplaceController {
    private final MarketplaceService marketplaceService;

    public MarketplaceController(MarketplaceService marketplaceService) { this.marketplaceService = marketplaceService; }

    @GetMapping("/categories")
    public List<CategoryView> categories() {
        return marketplaceService.categories().stream()
            .map(category -> new CategoryView(category.getId(), category.getName(), category.getSlug(), category.getDescription()))
            .toList();
    }

    @GetMapping("/services")
    public List<ServiceView> browse(@RequestParam(required = false) Long categoryId) {
        return marketplaceService.browse(categoryId);
    }

    @GetMapping("/services/{id}")
    public ServiceView get(@PathVariable Long id) { return marketplaceService.getActive(id); }

    @GetMapping("/services/mine")
    public List<ServiceView> mine(@AuthenticationPrincipal User seller) { return marketplaceService.mine(seller); }

    @PostMapping("/services")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceView create(@AuthenticationPrincipal User seller, @Valid @RequestBody ServiceInput input) {
        return marketplaceService.create(seller, input);
    }

    @PutMapping("/services/{id}")
    public ServiceView update(@PathVariable Long id, @AuthenticationPrincipal User seller,
                              @Valid @RequestBody ServiceInput input) {
        return marketplaceService.update(id, seller, input);
    }

    @DeleteMapping("/services/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void pause(@PathVariable Long id, @AuthenticationPrincipal User seller) {
        marketplaceService.pause(id, seller);
    }
}
