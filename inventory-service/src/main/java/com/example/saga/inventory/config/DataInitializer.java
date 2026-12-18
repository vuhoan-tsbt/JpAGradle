package com.example.saga.inventory.config;

import com.example.saga.inventory.entity.ProductInventory;
import com.example.saga.inventory.repository.ProductInventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * Seeds matching inventory stock for all 500 products across 5 categories (100 per category).
 */
@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedProducts(ProductInventoryRepository repository) {
        return args -> {
            if (repository.count() >= 500) {
                return;
            }

            List<ProductInventory> all = new ArrayList<>(500);
            all.addAll(List.of(
                    new ProductInventory("IPHONE-16", "iPhone 16 Pro 256GB Titan Sa Mạc", 6),
                    new ProductInventory("IPHONE-15", "iPhone 15 Pro Max 256GB Titan Tự Nhiên", 5),
                    new ProductInventory("SAMSUNG-S24", "Samsung Galaxy S24 Ultra 5G 256GB", 4),
                    new ProductInventory("WATCH-ULTRA2", "Apple Watch Ultra 2 GPS + Cellular 49mm", 3),
                    new ProductInventory("WATCH-S10", "Apple Watch Series 10 46mm Nhôm Đen Bóng", 8),
                    new ProductInventory("AIRPODS-PRO", "Apple AirPods Pro 2 (USB-C) MagSafe", 12),
                    new ProductInventory("AIRPODS-MAX", "Apple AirPods Max USB-C Midnight", 3),
                    new ProductInventory("SONY-XM5", "Tai nghe Sony WH-1000XM5 Chống Ồn", 6),
                    new ProductInventory("LOGI-MX3S", "Chuột Không Dây Logitech MX Master 3S", 15),
                    new ProductInventory("RAZER-VIPER", "Chuột Gaming Razer Viper V3 Pro Không Dây", 7),
                    new ProductInventory("APPLE-MOUSE", "Chuột Apple Magic Mouse 3 USB-C", 9),
                    new ProductInventory("MACBOOK-M3", "MacBook Pro 14\" M3 16GB/512GB", 2)
            ));

            addGenerated(all, "PHONE", 97, new String[]{
                    "iPhone 16", "iPhone 15 Plus", "Samsung Galaxy S25", "Samsung Galaxy Z Flip 6",
                    "Xiaomi 14 Ultra", "OPPO Find X8 Pro", "Google Pixel 9 Pro", "ASUS ROG Phone 8"
            }, new String[]{"128GB", "256GB", "512GB", "1TB"}, new String[]{"Đen", "Trắng", "Titan", "Xanh"});

            addGenerated(all, "WATCH", 98, new String[]{
                    "Apple Watch Series 10", "Apple Watch Series 9", "Apple Watch SE 2", "Apple Watch Ultra 2",
                    "Samsung Galaxy Watch 7", "Garmin Fenix 8", "Garmin Forerunner 965", "Huawei Watch GT 5 Pro"
            }, new String[]{"41mm", "42mm", "44mm", "46mm", "49mm"}, new String[]{"GPS", "LTE", "Titan", "Thép"});

            addGenerated(all, "HEADPHONE", 97, new String[]{
                    "AirPods 4 ANC", "AirPods Pro 2", "Sony WF-1000XM5", "Bose QuietComfort Ultra",
                    "Sennheiser Momentum 4", "Marshall Major V", "JBL Tour One M2", "Beats Studio Pro"
            }, new String[]{"USB-C", "Bluetooth 5.3", "Hi-Res", "ANC Pro"}, new String[]{"Đen", "Bạc", "Kem", "Xanh Navy"});

            addGenerated(all, "MOUSE", 97, new String[]{
                    "Logitech G Pro X Superlight 2", "Logitech MX Anywhere 3S", "Logitech Lift Vertical",
                    "Razer DeathAdder V3 Pro", "Razer Basilisk V3 Pro", "Keychron M3 Mini", "Pulsar X2V2", "SteelSeries Aerox 5"
            }, new String[]{"8K Wireless", "Bluetooth", "Silent", "Pro Edition"}, new String[]{"Đen", "Trắng", "Xám", "Hồng"});

            addGenerated(all, "LAPTOP", 99, new String[]{
                    "MacBook Air 15\" M3", "MacBook Pro 16\" M4 Pro", "Dell XPS 14 OLED", "ThinkPad X1 Carbon Gen 12",
                    "ASUS ROG Zephyrus G16", "HP Spectre x360 14", "Lenovo Yoga Pro 9i", "MSI Prestige 16 AI"
            }, new String[]{"16GB/512GB", "16GB/1TB", "32GB/1TB", "36GB/2TB"}, new String[]{"Bạc", "Xám Đen", "Xanh Đêm", "Bạch Kim"});

            List<ProductInventory> missing = all.stream()
                    .filter(item -> !repository.existsById(item.getProductCode()))
                    .toList();

            if (!missing.isEmpty()) {
                repository.saveAll(missing);
                log.info("Seeded {} inventory records (total inventory size: {}).", missing.size(), repository.count());
            }
        };
    }

    private void addGenerated(
            List<ProductInventory> target,
            String category,
            int count,
            String[] models,
            String[] variants,
            String[] colors
    ) {
        for (int i = 1; i <= count; i++) {
            String code = String.format("%s-%03d", category, i);
            String name = models[(i - 1) % models.length] + " "
                    + variants[(i - 1) % variants.length] + " ("
                    + colors[(i - 1) % colors.length] + ")";
            int stock = 2 + ((i * 7) % 24);
            target.add(new ProductInventory(code, name, stock));
        }
    }
}
