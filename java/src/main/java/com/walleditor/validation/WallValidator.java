package com.walleditor.validation;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Валидация параметров стены для диалога «Свойства стены» (задача WE-1847). */
public final class WallValidator {

    private record Range(double min, double max) { }

    private static final Map<Material, Range> THICKNESS_RANGE_MM = new EnumMap<>(Map.of(
            Material.CONCRETE, new Range(100, 1200),
            Material.BRICK, new Range(120, 770),
            Material.AERATED_CONCRETE, new Range(75, 500),
            Material.WOOD, new Range(50, 300)));

    private static final Map<Material, Double> LOAD_BEARING_MIN_THICKNESS_MM = new EnumMap<>(Map.of(
            Material.CONCRETE, 160.0,
            Material.BRICK, 250.0,
            Material.AERATED_CONCRETE, 200.0));

    private static final Map<LengthUnit, Double> MILLIMETERS_PER_UNIT = new EnumMap<>(Map.of(
            LengthUnit.MILLIMETERS, 1.0,
            LengthUnit.METERS, 1000.0));

    private static final double MIN_HEIGHT_MM = 2000;
    private static final double MAX_HEIGHT_MM = 6000;
    private static final double MAX_OPENINGS_SHARE = 0.6;

    private WallValidator() { }

    public static ValidationResult validate(WallParameters p) {
        Objects.requireNonNull(p, "p");

        List<ValidationError> errors = new ArrayList<>();

        double thicknessMm = toMillimeters(p.getThickness(), p.getUnit());
        double heightMm = toMillimeters(p.getHeight(), p.getUnit());

        Range range = THICKNESS_RANGE_MM.get(p.getMaterial());
        Double loadBearingMin = LOAD_BEARING_MIN_THICKNESS_MM.get(p.getMaterial());
        if (thicknessMm < range.min() || thicknessMm > range.max()) {
            errors.add(new ValidationError(WallField.THICKNESS,
                    String.format("Толщина должна быть от %.0f до %.0f мм", range.min(), range.max())));
        } else if (p.isLoadBearing() && loadBearingMin != null && thicknessMm <= loadBearingMin) {
            errors.add(new ValidationError(WallField.THICKNESS,
                    String.format("Несущая стена из этого материала должна быть не тоньше %.0f мм", loadBearingMin)));
        }

        if (heightMm < MIN_HEIGHT_MM || heightMm > MAX_HEIGHT_MM) {
            errors.add(new ValidationError(WallField.HEIGHT,
                    String.format("Высота должна быть от %.0f до %.0f мм", MIN_HEIGHT_MM, MAX_HEIGHT_MM)));
        }

        if (p.getLength() <= 0) {
            errors.add(new ValidationError(WallField.LENGTH,
                    "Длина должна быть больше нуля"));
        }

        if (p.getOpeningsWidth() < 0) {
            errors.add(new ValidationError(WallField.OPENINGS_WIDTH,
                    "Ширина проёмов не может быть отрицательной"));
        } else if (p.getOpeningsWidth() > p.getLength() * MAX_OPENINGS_SHARE) {
            errors.add(new ValidationError(WallField.OPENINGS_WIDTH,
                    "Проёмы не могут занимать больше 60% длины стены"));
        }

        return new ValidationResult(errors);
    }

    private static double toMillimeters(double value, LengthUnit unit) {
        Double factor = MILLIMETERS_PER_UNIT.get(unit);
        return factor != null ? value * factor : value;
    }
}
