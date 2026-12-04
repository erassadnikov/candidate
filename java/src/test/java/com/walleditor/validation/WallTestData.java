package com.walleditor.validation;

final class WallTestData {

    private WallTestData() {
    }

    /**
     * Создаёт новую ненесущую кирпичную стену с допустимыми параметрами в миллиметрах.
     * Каждый тест может изменить нужные поля, не затрагивая данные других тестов.
     */
    static WallParameters nonLoadBearingBrickWall() {
        return new WallParameters()
                .setMaterial(Material.BRICK)
                .setUnit(LengthUnit.MILLIMETERS)
                .setThickness(300)
                .setHeight(3000)
                .setLength(6000)
                .setOpeningsWidth(1800)
                .setLoadBearing(false);
    }
}
