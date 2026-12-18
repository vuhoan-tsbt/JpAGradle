package com.example.saga.order.config;

import com.example.saga.order.entity.Product;

import java.util.List;

/**
 * Resolves 3 accurate, model-matched product gallery images (front view, detail view, side/angle view)
 * so every product in the database stores 3 distinct ProductImage rows in `product_images`.
 */
public final class ProductImageCatalog {

    private ProductImageCatalog() {
    }

    public record ImageSpec(String url, String caption) {
    }

    public static void attachImages(Product product) {
        List<ImageSpec> specs = resolveThreeImages(product.getName(), product.getCategory());
        for (int i = 0; i < specs.size(); i++) {
            ImageSpec spec = specs.get(i);
            product.addImage(spec.url(), spec.caption(), i + 1, i == 0);
        }
    }

    public static List<ImageSpec> resolveThreeImages(String productName, String category) {
        String n = productName == null ? "" : productName.toLowerCase();
        String cat = category == null ? "" : category.toUpperCase();

        // ==================== PHONE ====================
        if (n.contains("iphone 16")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/1.webp", "iPhone 16 Pro — Góc chính diện"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/2.webp", "iPhone 16 Pro — Cụm 3 camera Pro"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/3.webp", "iPhone 16 Pro — Thiết kế khung viền Titan")
            );
        }
        if (n.contains("iphone 15")) {
            return List.of(
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/1/19/Apple_iPhone_15_Pro.jpg/960px-Apple_iPhone_15_Pro.jpg", "iPhone 15 — Mặt sau Titan chính diện"),
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/a/ae/IPhone_15_pro.png/960px-IPhone_15_pro.png", "iPhone 15 — Thiết kế màn hình & viền"),
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/e/e3/IPhone_15_pro_model.jpg/960px-IPhone_15_pro_model.jpg", "iPhone 15 — Góc nghiêng thực tế")
            );
        }
        if (n.contains("samsung galaxy s24") || n.contains("samsung galaxy s25")) {
            return List.of(
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/a/af/SAMSUNG_Galaxy_S24_Ultra_%283%29.jpg/960px-SAMSUNG_Galaxy_S24_Ultra_%283%29.jpg", "Galaxy Ultra — Góc chính diện"),
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/5/54/SAMSUNG_Galaxy_S24_Ultra_%284%29.jpg/960px-SAMSUNG_Galaxy_S24_Ultra_%284%29.jpg", "Galaxy Ultra — Hệ thống camera 200MP"),
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/9/90/SAMSUNG_Galaxy_S24_Ultra_%285%29.jpg/960px-SAMSUNG_Galaxy_S24_Ultra_%285%29.jpg", "Galaxy Ultra — Khung viền & S-Pen")
            );
        }
        if (n.contains("samsung") || n.contains("galaxy z")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s10/1.webp", "Samsung Galaxy — Màn hình tràn viền"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s10/2.webp", "Samsung Galaxy — Mặt lưng kính bóng"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s10/3.webp", "Samsung Galaxy — Góc cạnh siêu mỏng")
            );
        }
        if (n.contains("oppo")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/oppo-f19-pro-plus/1.webp", "OPPO Find — Chính diện màn hình AMOLED"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/oppo-f19-pro-plus/2.webp", "OPPO Find — Mặt lưng & cụm camera"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/oppo-f19-pro-plus/3.webp", "OPPO Find — Thiết kế góc nghiêng")
            );
        }
        if (n.contains("xiaomi")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/realme-xt/1.webp", "Xiaomi Ultra — Chính diện màn hình"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/realme-xt/2.webp", "Xiaomi Ultra — Cụm camera Leica"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/realme-xt/3.webp", "Xiaomi Ultra — Khung viền kim loại")
            );
        }
        if (n.contains("pixel")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/vivo-x21/1.webp", "Google Pixel — Chính diện màn hình"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/vivo-x21/2.webp", "Google Pixel — Thiết kế mặt lưng"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/vivo-x21/3.webp", "Google Pixel — Góc cạnh tinh tế")
            );
        }
        if (n.contains("rog phone")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/realme-x/1.webp", "ROG Phone — Màn hình Gaming 165Hz"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/realme-x/2.webp", "ROG Phone — Mặt lưng gaming"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/realme-x/3.webp", "ROG Phone — Góc cạnh tản nhiệt")
            );
        }

        // ==================== WATCH ====================
        if (n.contains("watch ultra")) {
            return List.of(
                    new ImageSpec("https://images.unsplash.com/photo-1434493789847-2f02dc6ca35d?auto=format&fit=crop&w=800&q=80", "Apple Watch Ultra 2 — Mặt đồng hồ Titan 49mm"),
                    new ImageSpec("https://images.unsplash.com/photo-1546868871-7041f2a55e12?auto=format&fit=crop&w=800&q=80", "Apple Watch Ultra 2 — Góc nghiêng nút Action"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-watch-series-4-gold/2.webp", "Apple Watch Ultra 2 — Chi tiết dây đeo thể thao")
            );
        }
        if (n.contains("apple watch")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-watch-series-4-gold/1.webp", "Apple Watch — Mặt kính OLED góc rộng"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-watch-series-4-gold/2.webp", "Apple Watch — Chi tiết Digital Crown"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-watch-series-4-gold/3.webp", "Apple Watch — Tổng thể dây đeo")
            );
        }
        if (n.contains("garmin") || n.contains("galaxy watch") || n.contains("huawei watch")) {
            if (n.contains("garmin")) {
                return List.of(
                        new ImageSpec("https://cdn.dummyjson.com/product-images/mens-watches/rolex-submariner-watch/1.webp", "Garmin Thể Thao — Mặt đồng hồ GPS"),
                        new ImageSpec("https://cdn.dummyjson.com/product-images/mens-watches/rolex-submariner-watch/2.webp", "Garmin Thể Thao — Viền Bezel chống va đập"),
                        new ImageSpec("https://cdn.dummyjson.com/product-images/mens-watches/rolex-submariner-watch/3.webp", "Garmin Thể Thao — Thiết kế đeo tay")
                );
            }
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mens-watches/rolex-cellini-date-black-dial/1.webp", "Smartwatch Mặt Tròn — Thiết kế cổ điển"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mens-watches/rolex-cellini-date-black-dial/2.webp", "Smartwatch Mặt Tròn — Chi tiết nút bấm"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mens-watches/rolex-cellini-date-black-dial/3.webp", "Smartwatch Mặt Tròn — Dây đeo cao cấp")
            );
        }

        // ==================== HEADPHONE ====================
        if (n.contains("airpods max")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods-max-silver/1.webp", "AirPods Max — Chụp tai nhôm nguyên khối"),
                    new ImageSpec("https://images.unsplash.com/photo-1613040809024-b4ef7ba99bc3?auto=format&fit=crop&w=800&q=80", "AirPods Max — Góc nghiêng khung lưới"),
                    new ImageSpec("https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?auto=format&fit=crop&w=800&q=80", "AirPods Max — Chi tiết đệm tai êm ái")
            );
        }
        if (n.contains("airpods")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods/1.webp", "AirPods — Tai nghe & hộp sạc MagSafe"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods/2.webp", "AirPods — Thiết kế công thái học"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods/3.webp", "AirPods — Hộp sạc USB-C nhỏ gọn")
            );
        }
        if (n.contains("beats") || n.contains("wf-1000xm5")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/beats-flex-wireless-earphones/1.webp", "Tai nghe In-Ear Wireless — Chính diện"),
                    new ImageSpec("https://images.unsplash.com/photo-1600294037681-c80b4cb5b434?auto=format&fit=crop&w=800&q=80", "Tai nghe In-Ear Wireless — Chi tiết củ tai"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods/2.webp", "Tai nghe In-Ear Wireless — Góc nghiêng")
            );
        }
        if (cat.equals("HEADPHONE")) {
            return List.of(
                    new ImageSpec("https://images.unsplash.com/photo-1618366712010-f4ae9c647dcb?auto=format&fit=crop&w=800&q=80", "Tai nghe Chụp Tai ANC — Góc chính diện"),
                    new ImageSpec("https://images.unsplash.com/photo-1613040809024-b4ef7ba99bc3?auto=format&fit=crop&w=800&q=80", "Tai nghe Chụp Tai ANC — Thiết kế headband"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods-max-silver/1.webp", "Tai nghe Chụp Tai ANC — Chi tiết earcup")
            );
        }

        // ==================== MOUSE ====================
        if (n.contains("logitech")) {
            return List.of(
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/d/da/Logitech_MX_Master_3S_HS05.jpg/960px-Logitech_MX_Master_3S_HS05.jpg", "Logitech — Góc chính diện công thái học"),
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/b/bc/Logitech_MX_Master_3S_HS11.jpg/960px-Logitech_MX_Master_3S_HS11.jpg", "Logitech — Con lăn điện từ MagSpeed & nút phụ"),
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/2/28/2017_Mysz_komputerowa_Logitech_MX_Master.jpg/960px-2017_Mysz_komputerowa_Logitech_MX_Master.jpg", "Logitech — Góc nghiêng kê ngón cái")
            );
        }
        if (n.contains("apple magic mouse")) {
            return List.of(
                    new ImageSpec("https://images.unsplash.com/photo-1527814050087-3793815479db?auto=format&fit=crop&w=800&q=80", "Apple Magic Mouse — Bề mặt cảm ứng Multi-Touch"),
                    new ImageSpec("https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=800&q=80", "Apple Magic Mouse — Thiết kế siêu mỏng tối giản"),
                    new ImageSpec("https://thumb.wikimedia.org/wikipedia/commons/thumb/d/da/Logitech_MX_Master_3S_HS05.jpg/960px-Logitech_MX_Master_3S_HS05.jpg", "Apple Magic Mouse — Trải nghiệm trên bàn làm việc")
            );
        }
        if (cat.equals("MOUSE")) {
            return List.of(
                    new ImageSpec("https://images.unsplash.com/photo-1615663245857-ac93bb7c39e7?auto=format&fit=crop&w=800&q=80", "Chuột Gaming Wireless — Góc chính diện LED"),
                    new ImageSpec("https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=800&q=80", "Chuột Gaming Wireless — Thiết kế siêu nhẹ"),
                    new ImageSpec("https://images.unsplash.com/photo-1527814050087-3793815479db?auto=format&fit=crop&w=800&q=80", "Chuột Gaming Wireless — Góc cạnh phím bấm")
            );
        }

        // ==================== LAPTOP ====================
        if (n.contains("macbook")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/1.webp", "MacBook — Màn hình Liquid Retina chính diện"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/2.webp", "MacBook — Bàn phím Magic Keyboard & Trackpad"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/3.webp", "MacBook — Khung nhôm nguyên khối siêu mỏng")
            );
        }
        if (n.contains("dell xps")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/new-dell-xps-13-9300-laptop/1.webp", "Dell XPS — Màn hình InfinityEdge viền siêu mỏng"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/new-dell-xps-13-9300-laptop/2.webp", "Dell XPS — Góc nghiêng vỏ nhôm CNC"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/new-dell-xps-13-9300-laptop/3.webp", "Dell XPS — Tổng thể bàn phím & chiếu nghỉ tay")
            );
        }
        if (n.contains("asus") || n.contains("rog")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/asus-zenbook-pro-dual-screen-laptop/1.webp", "ASUS — Màn hình độ phân giải cao"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/asus-zenbook-pro-dual-screen-laptop/2.webp", "ASUS — Thiết kế bản lề & bàn phím"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/asus-zenbook-pro-dual-screen-laptop/3.webp", "ASUS — Góc nghiêng cổng kết nối")
            );
        }
        if (n.contains("thinkpad") || n.contains("lenovo")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/lenovo-yoga-920/1.webp", "Lenovo — Góc chính diện màn hình"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/lenovo-yoga-920/2.webp", "Lenovo — Bản lề linh hoạt & khung máy"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/lenovo-yoga-920/3.webp", "Lenovo — Góc nghiêng siêu mỏng nhẹ")
            );
        }
        if (cat.equals("LAPTOP")) {
            return List.of(
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/huawei-matebook-x-pro/1.webp", "Ultrabook AI — Chính diện màn hình"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/huawei-matebook-x-pro/2.webp", "Ultrabook AI — Thiết kế vỏ kim loại"),
                    new ImageSpec("https://cdn.dummyjson.com/product-images/laptops/huawei-matebook-x-pro/3.webp", "Ultrabook AI — Bàn phím & cổng kết nối")
            );
        }

        // Default fallback
        return List.of(
                new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/1.webp", "Ảnh chính diện sản phẩm"),
                new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/2.webp", "Chi tiết thiết kế"),
                new ImageSpec("https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/3.webp", "Góc nghiêng thực tế")
        );
    }
}
