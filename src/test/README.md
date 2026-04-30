### Unit test
* **Vị trí lưu trữ**: Tất cả file test phải được đặt trong thư mục `src/test/ecosystem/` theo đúng cấu trúc package của class tương ứng.
* **Quy tắc đặt tên file**: Sử dụng định dạng `TênClass + Test.java` (Ví dụ: `WorldTest.java`, `HerbivoreTest.java`).
* **Quy tắc đặt tên phương thức**: Tên method test bắt đầu bằng tiền tố `should` để mô tả hành vi mong muốn (Ví dụ: `shouldDecreaseEnergyAfterEating()`).
* **Công cụ sử dụng**: Sử dụng **JUnit 5** với các annotation `@Test`, `@BeforeEach` và các hàm assert như `assertEquals`, `assertThrows`, `assertTrue`.
* **Lưu ý về GUI**: Các lớp giao diện khó test trực tiếp nên ưu tiên sử dụng Mock Object.

### OOP Core & Strategy
* **Các Class cần test**: `PositionTest`, `RandomMovementTest`, `HuntingMovementTest`.
* **Nội dung**:
    * `PositionTest`: Kiểm tra `distanceTo()` tính đúng khoảng cách, `adjacentCells()` trả về đúng 4 ô kề và xử lý đúng các ô ở biên lưới.
    * `HuntingMovementTest`: Đảm bảo di chuyển đúng hướng về phía thức ăn gần nhất và không di chuyển khi không có thức ăn trong bán kính cảm biến.
    * `RandomMovementTest`: Đảm bảo chỉ di chuyển vào ô trống và không vượt ra ngoài biên của lưới.

### World & Scenario
* **Các Class cần test**: `WorldTest`, `ScenarioTest`, `SimulationConfigTest`.
* **Nội dung**:
    * `WorldTest`: Kiểm tra `addLiving()` và `removeLiving()` có cập nhật đúng bộ đếm (counter), `getEntitiesInRadius()` lọc đúng đối tượng trong/ngoài bán kính và `notifyObservers()` gọi đủ các observer đã đăng ký.
    * `ScenarioTest`: Xác nhận các hàm `balanced()`, `overpopulation()` và `extinction()` khởi tạo đúng tỉ lệ các loài theo yêu cầu.
    * `SimulationConfigTest`: Kiểm tra hàm `validate()` để từ chối các giá trị âm và `applyDefaults()` để reset về giá trị mặc định.

### Animal Logic
* **Các Class cần test**: `HerbivoreTest`, `CarnivoreTest`, `EnergyFlowTrackerTest`.
* **Nội dung kiểm thử**:
    * `HerbivoreTest`: Test quy tắc ăn nhận 10% năng lượng, logic chết khi năng lượng ≤ 0, logic sinh sản khi vượt ngưỡng và hàm `isEdibleBy()`.
    * `CarnivoreTest`: Test việc nhận năng lượng từ thịt, xác định đúng loại con mồi và tự động chuyển sang `HuntingMovement` khi đói.
    * `EnergyFlowTrackerTest`: Kiểm tra tính toán tổng năng lượng từng bậc dinh dưỡng và lịch sử snapshot tăng đúng theo từng tick.

### Tracker & GUI Simulation
* **Các Class cần test**: `PopulationTrackerTest`, `AnimationTimerTest`, `SimulationPanelTest`.
* **Nội dung**:
    * `PopulationTrackerTest`: Đọc đúng dữ liệu counter O(1) từ World và tích lũy snapshot chính xác.
    * `AnimationTimerTest`: Kiểm tra việc thay đổi tốc độ mô phỏng, tạm dừng và tiếp tục hoạt động.
    * `SimulationPanelTest`: Kiểm tra việc nhận thông báo cập nhật từ World và hiển thị thông tin thực thể qua interface `Observable`.

### Plant & Frame
* **Các Class cần test**: `PlantTest`, `MainFrameTest`.
* **Nội dung**:
    * `PlantTest`: Kiểm tra giá trị dinh dưỡng, khả năng sinh sản theo tỉ lệ và tính đầy đủ của dữ liệu thống kê (`getStats`).
    * `MainFrameTest`: Đảm bảo `initObservers()` đăng ký đầy đủ 4 observer vào World và chuyển đổi đúng giữa các panel giao diện.

### Ví dụ cho HerbivoreTest

```bash
package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HerbivoreTest {

    private Herbivore herbivore;
    private Plant plant;

    // 1. Sử dụng @BeforeEach để thiết lập dữ liệu chuẩn bị trước MỖI test case
    @BeforeEach
    void setUp() {
        herbivore = new Herbivore();
        herbivore.setEnergy(50.0); // Năng lượng ban đầu của động vật ăn cỏ

        plant = new Plant();
        plant.setEnergy(100.0); // Năng lượng của thực vật
    }

    // 2. Tên method bắt đầu bằng "should" + mô tả hành vi
    // 3. Sử dụng @Test để đánh dấu đây là một test case của JUnit 5
    @Test
    void shouldIncreaseEnergyByTenPercentWhenEating() {
        // Thực thi hành động: Herbivore ăn Plant (nhận 10% năng lượng của Plant)
        herbivore.eat(plant);

        // 4. Sử dụng assertEquals để so sánh kết quả thực tế với kết quả kỳ vọng
        // Năng lượng kỳ vọng: 50.0 + (100.0 * 0.1) = 60.0
        assertEquals(60.0, herbivore.getEnergy(), "Năng lượng phải tăng lên 60.0 sau khi ăn");
    }

    @Test
    void shouldDieWhenEnergyDropsToZero() {
        // Giảm năng lượng xuống 0
        herbivore.setEnergy(0.0);
        herbivore.update(); // Cập nhật trạng thái tick

        // 5. Sử dụng assertTrue để kiểm tra một điều kiện logic phải là đúng
        assertTrue(herbivore.isDead(), "Động vật ăn cỏ phải chuyển trạng thái thành chết (dead) khi năng lượng <= 0");
    }

    @Test
    void shouldThrowExceptionWhenTargetIsNull() {
        // 6. Sử dụng assertThrows để kiểm tra xem hệ thống có ném ra lỗi đúng như thiết kế không
        assertThrows(IllegalArgumentException.class, () -> {
            herbivore.eat(null); // Cố tình truyền null vào hàm ăn
        }, "Hệ thống phải ném ra IllegalArgumentException khi mục tiêu ăn bị null");
    }
}
```

