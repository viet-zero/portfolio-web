package com.portfolio.marketplace;

import com.portfolio.entity.Category;
import com.portfolio.entity.ServiceListing;
import com.portfolio.entity.ServicePackage;
import com.portfolio.entity.User;
import com.portfolio.repository.CategoryRepository;
import com.portfolio.repository.ServiceListingRepository;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MarketplaceService {
    private final CategoryRepository categoryRepository;
    private final ServiceListingRepository serviceRepository;

    public MarketplaceService(CategoryRepository categoryRepository, ServiceListingRepository serviceRepository) {
        this.categoryRepository = categoryRepository;
        this.serviceRepository = serviceRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> categories() { return categoryRepository.findByActiveTrueOrderByNameAsc(); }

    @Transactional(readOnly = true)
    public List<ServiceView> browse(Long categoryId) {
        List<ServiceListing> services = categoryId == null
            ? serviceRepository.findByStatusOrderByCreatedAtDesc(ServiceListing.Status.ACTIVE)
            : serviceRepository.findByStatusAndCategory_IdOrderByCreatedAtDesc(ServiceListing.Status.ACTIVE, categoryId);
        return services.stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public ServiceView getActive(Long id) {
        ServiceListing listing = serviceRepository.findByIdAndStatus(id, ServiceListing.Status.ACTIVE)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ"));
        return view(listing);
    }

    @Transactional(readOnly = true)
    public List<ServiceView> mine(User seller) {
        return serviceRepository.findBySeller_IdOrderByCreatedAtDesc(seller.getId()).stream().map(this::view).toList();
    }

    @Transactional
    public ServiceView create(User seller, ServiceInput input) {
        Category category = categoryRepository.findById(input.getCategoryId())
            .filter(Category::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Danh mục không tồn tại hoặc đã ngừng hoạt động"));
        ServiceListing listing = new ServiceListing();
        listing.setSeller(seller);
        listing.setCategory(category);
        listing.setTitle(input.getTitle().trim());
        listing.setDescription(input.getDescription().trim());
        listing.setDeliveryDays(input.getDeliveryDays());
        listing.setStatus(ServiceListing.Status.ACTIVE);
        listing.setSlug(slug(input.getTitle(), seller.getId()));
        applyPackages(listing, input);
        return view(serviceRepository.save(listing));
    }

    @Transactional
    public ServiceView update(Long id, User seller, ServiceInput input) {
        ServiceListing listing = owned(id, seller);
        Category category = categoryRepository.findById(input.getCategoryId())
            .filter(Category::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Danh mục không tồn tại hoặc đã ngừng hoạt động"));
        listing.setCategory(category);
        listing.setTitle(input.getTitle().trim());
        listing.setDescription(input.getDescription().trim());
        listing.setDeliveryDays(input.getDeliveryDays());
        applyPackages(listing, input);
        return view(serviceRepository.save(listing));
    }

    @Transactional
    public void pause(Long id, User seller) {
        ServiceListing listing = owned(id, seller);
        listing.setStatus(ServiceListing.Status.PAUSED);
        serviceRepository.save(listing);
    }

    private ServiceListing owned(Long id, User seller) {
        return serviceRepository.findByIdAndSeller_Id(id, seller.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ của tài khoản này"));
    }

    private void applyPackages(ServiceListing listing, ServiceInput input) {
        listing.clearPackages();
        for (PackageInput item : input.getPackages()) {
            listing.addPackage(new ServicePackage(item.getName().trim(), item.getDescription(), item.getPrice(),
                item.getDeliveryDays(), item.getRevisionLimit()));
        }
    }

    private String slug(String title, Long sellerId) {
        String normalized = Normalizer.normalize(title, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-|-$", "");
        if (normalized.isBlank()) normalized = "dich-vu";
        return normalized.substring(0, Math.min(normalized.length(), 150)) + "-" + sellerId + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private ServiceView view(ServiceListing listing) {
        List<PackageView> packages = listing.getPackages().stream()
            .map(item -> new PackageView(item.getId(), item.getName(), item.getDescription(), item.getPrice(),
                item.getDeliveryDays(), item.getRevisionLimit())).toList();
        var minimum = packages.stream().map(PackageView::price).min(java.math.BigDecimal::compareTo).orElse(java.math.BigDecimal.ZERO);
        return new ServiceView(listing.getId(), listing.getSeller().getId(), listing.getSeller().getFullName(),
            listing.getCategory().getId(), listing.getCategory().getName(), listing.getTitle(), listing.getSlug(),
            listing.getDescription(), listing.getStatus().name(), listing.getDeliveryDays(), minimum,
            listing.getCreatedAt(), packages);
    }
}
