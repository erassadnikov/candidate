package com.walleditor.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.qameta.allure.Story;
import io.qameta.allure.model.Link;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Epic("WE-1847")
@Feature("Валидация параметров стены")
class WallValidatorTest {

    @Story("VAL-01 — Допустимая толщина по материалу")
    @Description("Ненесущая стена. Толщина входит в диапазон выбранного материала. Ожидается успешная валидация.")
    @Tag("smoke")
    @Tag("regression")
    @ParameterizedTest(name = "VAL-01 · {0}: толщина {2} мм в диапазоне")
    @CsvSource({
            "Бетон, CONCRETE, 300",
            "Кирпич, BRICK, 300",
            "Газобетон, AERATED_CONCRETE, 250",
            "Дерево, WOOD, 150"
    })
    void val01_thicknessWithinMaterialRange_isValid(String materialName, Material material, int thickness) {
        WallParameters wall = WallTestData.nonLoadBearingBrickWall()
                .setMaterial(material)
                .setThickness(thickness);

        ValidationResult result = WallValidator.validate(wall);

        assertTrue(result.isValid(), () -> materialName + ": " + result.getErrors());
    }

    @Story("VAL-02 — Толщина ниже минимума материала")
    @Description("Проверяем по одному значению ниже минимума для каждого материала. Ожидается ошибка толщины.")
    @Tag("regression")
    @ParameterizedTest(name = "VAL-02 · {0}: толщина {2} мм ниже минимума")
    @CsvSource({
            "Бетон, CONCRETE, 99",
            "Кирпич, BRICK, 119",
            "Газобетон, AERATED_CONCRETE, 74",
            "Дерево, WOOD, 49"
    })
    void val02_rejectsThicknessBelowMaterialRange(String materialName, Material material, int thickness) {
        WallParameters wall = WallTestData.nonLoadBearingBrickWall()
                .setMaterial(material)
                .setThickness(thickness);

        ValidationResult result = WallValidator.validate(wall);

        WallAssertions.assertHasError(result, WallField.THICKNESS);
    }

    @Story("VAL-03 — Толщина выше максимума материала")
    @Description("Проверяем по одному значению выше максимума для каждого материала. Ожидается ошибка толщины.")
    @Tag("regression")
    @ParameterizedTest(name = "VAL-03 · {0}: толщина {2} мм выше максимума")
    @CsvSource({
            "Бетон, CONCRETE, 1201",
            "Кирпич, BRICK, 771",
            "Газобетон, AERATED_CONCRETE, 501",
            "Дерево, WOOD, 301"
    })
    void val03_rejectsThicknessAboveMaterialRange(String materialName, Material material, int thickness) {
        WallParameters wall = WallTestData.nonLoadBearingBrickWall()
                .setMaterial(material)
                .setThickness(thickness);

        ValidationResult result = WallValidator.validate(wall);

        WallAssertions.assertHasError(result, WallField.THICKNESS);
    }

    @Story("VAL-04 — Толщина и признак несущей стены")
    @Description("Толщина на 1 мм ниже минимума несущей стены. Ошибка толщины ожидается только при включённом признаке несущей стены.")
    @Tag("regression")
    @ParameterizedTest(name = "VAL-04 · {0}: {2} мм, несущая = {3}")
    @CsvSource({
            "Бетон, CONCRETE, 159, false",
            "Бетон, CONCRETE, 159, true",
            "Кирпич, BRICK, 249, false",
            "Кирпич, BRICK, 249, true",
            "Газобетон, AERATED_CONCRETE, 199, false",
            "Газобетон, AERATED_CONCRETE, 199, true"
    })
    void val04_appliesMinimumOnlyToLoadBearingWalls(String materialName, Material material, int thickness, boolean loadBearing) {
        WallParameters wall = WallTestData.nonLoadBearingBrickWall()
                .setMaterial(material)
                .setThickness(thickness)
                .setLoadBearing(loadBearing);

        ValidationResult result = WallValidator.validate(wall);

        if (loadBearing) {
            WallAssertions.assertHasError(result, WallField.THICKNESS);
        } else {
            WallAssertions.assertHasNoError(result, WallField.THICKNESS);
        }
    }

    @Story("VAL-05 — Точный минимум несущей стены")
    @Description("Толщина равна минимуму несущей стены. Ошибки толщины быть не должно.")
    @Issue("BUG-01")
    @Tag("smoke")
    @Tag("regression")
    @ParameterizedTest(name = "VAL-05 · {0}: {2} мм — точный минимум")
    @CsvSource({
            "Бетон, CONCRETE, 160",
            "Кирпич, BRICK, 250",
            "Газобетон, AERATED_CONCRETE, 200"
    })
    void val05_acceptsExactLoadBearingMinimum(String materialName, Material material, int thickness) {
        WallParameters wall = WallTestData.nonLoadBearingBrickWall()
                .setMaterial(material)
                .setThickness(thickness)
                .setLoadBearing(true);

        ValidationResult result = WallValidator.validate(wall);

        WallAssertions.assertHasNoError(result, WallField.THICKNESS);
    }

    @Story("VAL-06 — Границы высоты")
    @Description("Проверяем высоту на 1 мм по обе стороны от минимальной и максимальной границ.")
    @Tag("regression")
    @ParameterizedTest(name = "VAL-06 · высота {0} мм, допустима = {1}")
    @CsvSource({
            "1999, false",
            "2001, true",
            "5999, true",
            "6001, false"
    })
    void val06_checksHeightAroundLimits(int height, boolean expectedValid) {
        WallParameters wall = WallTestData.nonLoadBearingBrickWall()
                .setHeight(height);

        ValidationResult result = WallValidator.validate(wall);

        if (expectedValid) {
            assertTrue(result.isValid(), result.getErrors().toString());
        } else {
            WallAssertions.assertHasError(result, WallField.HEIGHT);
        }
    }

    @Story("VAL-07 — Предел доли проёмов")
    @Description("При доле проёмов до 60% включительно стена допустима. Превышение порога проверяем изменением ширины проёмов и длины стены.")
    @Tag("regression")
    @ParameterizedTest(name = "VAL-07 · длина {0} мм, проёмы {1} мм, допустимо = {2}")
    @CsvSource({
            "6000, 3599, true",
            "6000, 3600, true",
            "6000, 3601, false",
            "5999, 3600, false"
    })
    void val07_limitsOpeningsToSixtyPercent(int length, int openingsWidth, boolean expectedValid) {
        WallParameters wall = WallTestData.nonLoadBearingBrickWall()
                .setLength(length)
                .setOpeningsWidth(openingsWidth);

        ValidationResult result = WallValidator.validate(wall);

        assertEquals(expectedValid, result.isValid(), result.getErrors().toString());
    }

    @Story("VAL-08 — Единицы измерения")
    @Description("Эквивалентные физические размеры должны давать одинаковый результат. Проверяем допустимую стену и стену высотой более 6 м.")
    @Tag("smoke")
    @Tag("regression")
    @ParameterizedTest(name = "VAL-08 · высота {3} {0}, допустима = {6}")
    @CsvSource({
            "см, CENTIMETERS, 30, 300, 600, 180, true",
            "м, METERS, 0.3, 3, 6, 1.8, true",
            "мм, MILLIMETERS, 300, 6100, 6000, 1800, false",
            "см, CENTIMETERS, 30, 610, 600, 180, false",
            "м, METERS, 0.3, 6.1, 6, 1.8, false"
    })
    void val08_validatesEquivalentDimensionsAcrossUnits(String unitName, LengthUnit unit, double thickness, double height,
                                                 double length, double openingsWidth, boolean expectedValid) {
        if (unit == LengthUnit.CENTIMETERS && expectedValid) {
            Allure.getLifecycle().updateTestCase(test -> test.getLinks()
                    .add(new Link().setName("BUG-02").setType("issue")));
        }

        WallParameters wall = WallTestData.nonLoadBearingBrickWall()
                .setUnit(unit)
                .setThickness(thickness)
                .setHeight(height)
                .setLength(length)
                .setOpeningsWidth(openingsWidth);

        ValidationResult result = WallValidator.validate(wall);

        if (expectedValid) {
            assertTrue(result.isValid(), result.getErrors().toString());
        } else {
            WallAssertions.assertHasError(result, WallField.HEIGHT);
        }
    }
}
