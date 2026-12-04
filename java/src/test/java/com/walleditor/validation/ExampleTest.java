package com.walleditor.validation;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Пример теста. Показывает, как вызывать валидатор. Ваши тесты можно писать рядом. */
@Epic("WE-1847")
@Feature("Валидация параметров стены")
class ExampleTest {

    @Story("Допустимые параметры кирпичной стены")
    @DisplayName("Пример: кирпичная несущая стена толщиной 380 мм")
    @Description("Толщина 380 мм, высота 3000 мм, длина 6000 мм, проёмы 1800 мм. Ожидается успешная валидация.")
    @Tag("regression")
    @Test
    void example_typicalBrickWall_isValid() {
        WallParameters wall = new WallParameters()
                .setMaterial(Material.BRICK)
                .setUnit(LengthUnit.MILLIMETERS)
                .setThickness(380)
                .setHeight(3000)
                .setLength(6000)
                .setOpeningsWidth(1800)
                .setLoadBearing(true);

        ValidationResult result = WallValidator.validate(wall);

        assertTrue(result.isValid(), result.getErrors().toString());
    }
}
