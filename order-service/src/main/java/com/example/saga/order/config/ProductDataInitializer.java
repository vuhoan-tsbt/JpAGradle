package com.example.saga.order.config;

import com.example.saga.order.entity.Product;
import com.example.saga.order.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Seeds exactly 500 products evenly distributed across 5 categories (100 per category):
 * PHONE, WATCH, HEADPHONE, MOUSE, LAPTOP — each with realistic specs, pricing, and releaseDate.
 */
@Configuration
public class ProductDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(ProductDataInitializer.class);

    @Bean
    CommandLineRunner seedProductCatalog(ProductRepository repository) {
        return args -> {
            List<Product> toSave = new ArrayList<>(500);

            // 12 flagship featured products
            List<Product> flagships = List.of(
                    new Product("IPHONE-16", "iPhone 16 Pro 256GB Titan Sa Mạc", "PHONE", new BigDecimal("1249.00"),
                            "Chip A18 Pro siêu mạnh, nút Camera Control mới, màn hình 6.3\" ProMotion 120Hz.",
                            "6.3\" OLED 120Hz · Chip A18 Pro · 256GB · Camera 48MP Fusion", "Mới ra mắt", LocalDate.of(2025, 9, 20)),
                    new Product("IPHONE-15", "iPhone 15 Pro Max 256GB Titan Tự Nhiên", "PHONE", new BigDecimal("1149.00"),
                            "Khung Titan chuẩn hàng không vũ trụ, ống kính Telephoto 5x, chip A17 Pro.",
                            "6.7\" Super Retina XDR · Chip A17 Pro · 256GB · USB-C 10Gbps", "Bán chạy", LocalDate.of(2024, 9, 22)),
                    new Product("SAMSUNG-S24", "Samsung Galaxy S24 Ultra 5G 256GB", "PHONE", new BigDecimal("1099.00"),
                            "Quyền năng Galaxy AI, khung viền Titan, bút S-Pen tích hợp, camera 200MP.",
                            "6.8\" QHD+ 120Hz · Snapdragon 8 Gen 3 · Camera 200MP · Pin 5000mAh", "Giảm sâu", LocalDate.of(2024, 1, 31)),

                    new Product("WATCH-ULTRA2", "Apple Watch Ultra 2 GPS + Cellular 49mm", "WATCH", new BigDecimal("799.00"),
                            "Vỏ Titan siêu bền, màn hình 3000 nits sáng nhất, pin lên đến 72 giờ chế độ tiết kiệm.",
                            "49mm Titan · Chip S9 SiP · Chống nước 100m · GPS băng tần kép", "Flagship", LocalDate.of(2025, 9, 15)),
                    new Product("WATCH-S10", "Apple Watch Series 10 46mm Nhôm Đen Bóng", "WATCH", new BigDecimal("429.00"),
                            "Thiết kế mỏng nhất từ trước đến nay, màn hình OLED góc rộng, sạc nhanh 30 phút đạt 80%.",
                            "46mm · Chip S10 · Đo ECG & Nhịp tim · Chống nước 50m", "Mới", LocalDate.of(2025, 9, 20)),

                    new Product("AIRPODS-PRO", "Apple AirPods Pro 2 (USB-C) MagSafe", "HEADPHONE", new BigDecimal("229.00"),
                            "Chống ồn chủ động gấp 2 lần, âm thanh thích ứng, tìm chính xác qua chip U1.",
                            "Chip H2 · ANC chủ động · Chống bụi nước IP54 · Pin 30 giờ", "Phổ biến", LocalDate.of(2024, 10, 12)),
                    new Product("AIRPODS-MAX", "Apple AirPods Max USB-C Midnight", "HEADPHONE", new BigDecimal("529.00"),
                            "Âm thanh Hi-Fi chuẩn phòng thu, chụp tai nhôm nguyên khối, âm thanh không gian cá nhân hóa.",
                            "Driver 40mm · Chống ồn ANC · Lossless USB-C · Pin 20 giờ", "Cao cấp", LocalDate.of(2025, 3, 18)),
                    new Product("SONY-XM5", "Tai nghe Sony WH-1000XM5 Chống Ồn", "HEADPHONE", new BigDecimal("329.00"),
                            "Hệ thống 8 micro chống ồn hàng đầu phân khúc, hỗ trợ LDAC Hi-Res Audio Wireless.",
                            "Driver 30mm · Pin 30 giờ · Sạc 3 phút nghe 3 giờ · Multipoint", "Giảm sâu", LocalDate.of(2024, 5, 10)),

                    new Product("LOGI-MX3S", "Chuột Không Dây Logitech MX Master 3S", "MOUSE", new BigDecimal("99.00"),
                            "Cảm biến 8000 DPI di trên mặt kính, con lăn điện từ MagSpeed, click yên tĩnh Quiet Clicks.",
                            "8000 DPI · Bluetooth / Bolt · Pin 70 ngày · Sạc USB-C", "Best Seller", LocalDate.of(2024, 6, 15)),
                    new Product("RAZER-VIPER", "Chuột Gaming Razer Viper V3 Pro Không Dây", "MOUSE", new BigDecimal("149.00"),
                            "Siêu nhẹ chỉ 54g, cảm biến Focus Pro 35K Gen-2, Polling Rate 8000Hz chuyên Esport.",
                            "54g · 35,000 DPI · Switch Quang Gen-3 · Pin 95 giờ", "Gaming", LocalDate.of(2025, 4, 22)),
                    new Product("APPLE-MOUSE", "Chuột Apple Magic Mouse 3 USB-C", "MOUSE", new BigDecimal("89.00"),
                            "Bề mặt Multi-Touch cảm ứng vuốt đa điểm mượt mà cho macOS, pin sạc dùng hơn 1 tháng.",
                            "Multi-Touch · Bluetooth · Cổng USB-C · Tối ưu macOS", "Chính hãng", LocalDate.of(2024, 11, 8)),

                    new Product("MACBOOK-M3", "MacBook Pro 14\" M3 16GB/512GB", "LAPTOP", new BigDecimal("1899.00"),
                            "Hiệu năng mạnh mẽ cho lập trình & sáng tạo nội dung, màn hình Liquid Retina XDR 120Hz.",
                            "Chip Apple M3 · RAM 16GB · SSD 512GB · Pin 22 giờ", "Trả góp 0%", LocalDate.of(2025, 2, 14))
            );
            toSave.addAll(flagships);

            // Generate remaining 488 products so each of the 5 categories has exactly 100 items
            generateCategory(toSave, "PHONE", 97, new String[]{
                    "iPhone 16", "iPhone 15 Plus", "Samsung Galaxy S25", "Samsung Galaxy Z Flip 6",
                    "Xiaomi 14 Ultra", "OPPO Find X8 Pro", "Google Pixel 9 Pro", "ASUS ROG Phone 8"
            }, new String[]{"128GB", "256GB", "512GB", "1TB"}, new String[]{"Đen", "Trắng", "Titan", "Xanh"}, 499, 1499);

            generateCategory(toSave, "WATCH", 98, new String[]{
                    "Apple Watch Series 10", "Apple Watch Series 9", "Apple Watch SE 2", "Apple Watch Ultra 2",
                    "Samsung Galaxy Watch 7", "Garmin Fenix 8", "Garmin Forerunner 965", "Huawei Watch GT 5 Pro"
            }, new String[]{"41mm", "42mm", "44mm", "46mm", "49mm"}, new String[]{"GPS", "LTE", "Titan", "Thép"}, 199, 899);

            generateCategory(toSave, "HEADPHONE", 97, new String[]{
                    "AirPods 4 ANC", "AirPods Pro 2", "Sony WF-1000XM5", "Bose QuietComfort Ultra",
                    "Sennheiser Momentum 4", "Marshall Major V", "JBL Tour One M2", "Beats Studio Pro"
            }, new String[]{"USB-C", "Bluetooth 5.3", "Hi-Res", "ANC Pro"}, new String[]{"Đen", "Bạc", "Kem", "Xanh Navy"}, 79, 549);

            generateCategory(toSave, "MOUSE", 97, new String[]{
                    "Logitech G Pro X Superlight 2", "Logitech MX Anywhere 3S", "Logitech Lift Vertical",
                    "Razer DeathAdder V3 Pro", "Razer Basilisk V3 Pro", "Keychron M3 Mini", "Pulsar X2V2", "SteelSeries Aerox 5"
            }, new String[]{"8K Wireless", "Bluetooth", "Silent", "Pro Edition"}, new String[]{"Đen", "Trắng", "Xám", "Hồng"}, 39, 189);

            generateCategory(toSave, "LAPTOP", 99, new String[]{
                    "MacBook Air 15\" M3", "MacBook Pro 16\" M4 Pro", "Dell XPS 14 OLED", "ThinkPad X1 Carbon Gen 12",
                    "ASUS ROG Zephyrus G16", "HP Spectre x360 14", "Lenovo Yoga Pro 9i", "MSI Prestige 16 AI"
            }, new String[]{"16GB/512GB", "16GB/1TB", "32GB/1TB", "36GB/2TB"}, new String[]{"Bạc", "Xám Đen", "Xanh Đêm", "Bạch Kim"}, 899, 2899);

            List<Product> newOnly = toSave.stream()
                    .filter(p -> !repository.existsById(p.getProductCode()))
                    .toList();

            if (!newOnly.isEmpty()) {
                newOnly.forEach(ProductImageCatalog::attachImages);
                repository.saveAll(newOnly);
                log.info("Seeded {} products (with 3 images each) into order_db (total: {}).",
                        newOnly.size(), repository.count());
            }

            // Backfill 3 accurate images for any existing products that do not have images in product_images yet
            List<Product> withoutImages = repository.findAll().stream()
                    .filter(p -> p.getImages() == null || p.getImages().size() < 3)
                    .toList();
            if (!withoutImages.isEmpty()) {
                for (Product p : withoutImages) {
                    p.clearImages();
                    ProductImageCatalog.attachImages(p);
                }
                repository.saveAll(withoutImages);
                log.info("Backfilled 3 model-matched images into product_images for {} existing products.", withoutImages.size());
            }
        };
    }

    private void generateCategory(
            List<Product> target,
            String category,
            int count,
            String[] models,
            String[] variants,
            String[] colors,
            int minPrice,
            int maxPrice
    ) {
        String[] badges = {"Mới ra mắt", "Bán chạy", "Trả góp 0%", "Giảm sâu", "Chính hãng"};
        LocalDate baseDate = LocalDate.of(2026, 12, 1);

        for (int i = 1; i <= count; i++) {
            String code = String.format("%s-%03d", category, i);
            String model = models[(i - 1) % models.length];
            String variant = variants[(i - 1) % variants.length];
            String color = colors[(i - 1) % colors.length];
            String name = model + " " + variant + " (" + color + ")";
            int priceVal = minPrice + ((i * 37) % Math.max(1, (maxPrice - minPrice)));
            BigDecimal price = BigDecimal.valueOf(priceVal).setScale(2);
            LocalDate releaseDate = baseDate.minusDays((long) i * 11L);
            String badge = badges[i % badges.length];
            String desc = "Phiên bản chính hãng " + name + " thiết kế hiện đại, hiệu năng ổn định, bảo hành 12 tháng.";
            String specs = variant + " · Màu " + color + " · Ra mắt " + releaseDate.getYear() + " · Chính hãng";

            target.add(new Product(code, name, category, price, desc, specs, badge, releaseDate));
        }
    }
}
